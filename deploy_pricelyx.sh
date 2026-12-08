#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

APP_FOLDER="Pricelyx_v1.0.0.66"
OUT_DIR="/sdcard/Download/${APP_FOLDER}"
mkdir -p "${OUT_DIR}"

if [ -z "${GITHUB_TOKEN:-}" ] && [ -f "$HOME/.git-credentials" ]; then
  GITHUB_TOKEN=$(grep -oE '(ghp|gho)_[A-Za-z0-9_]+' "$HOME/.git-credentials" | head -n1 || true)
fi
if [ -z "${GITHUB_TOKEN:-}" ] && [ -f "$HOME/.bashrc" ]; then
  GITHUB_TOKEN=$(grep -oE '(ghp|gho)_[A-Za-z0-9_]+' "$HOME/.bashrc" | head -n1 || true)
fi

if [ -z "${GITHUB_TOKEN:-}" ]; then
  echo "ERROR: GITHUB_TOKEN (ghp_/gho_) not found in environment, ~/.git-credentials, or ~/.bashrc" | tee "${OUT_DIR}/error_log.txt"
  exit 1
fi

REPO_NAME="${APP_FOLDER}"
GH_USER=$(curl -s -H "Authorization: token ${GITHUB_TOKEN}" https://api.github.com/user | python3 -c "import sys,json; print(json.load(sys.stdin).get('login',''))")

if [ -z "${GH_USER}" ]; then
  echo "ERROR: Invalid GitHub token or no network." | tee "${OUT_DIR}/build_error.log"
  exit 1
fi

PAYLOAD_PRIV=$(python3 -c 'import json,sys; print(json.dumps({"name":sys.argv[1],"private":True}))' "${REPO_NAME}")
PAYLOAD_PUB=$(python3 -c 'import json,sys; print(json.dumps({"name":sys.argv[1],"private":False}))' "${REPO_NAME}")
HTTP_CODE=$(curl -s -o "$HOME/.gh_repo.json" -w "%{http_code}" -H "Authorization: token ${GITHUB_TOKEN}" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" -X POST https://api.github.com/user/repos -d "${PAYLOAD_PRIV}")
if [ "$HTTP_CODE" != "201" ] && [ "$HTTP_CODE" != "422" ]; then
  HTTP_CODE=$(curl -s -o "$HOME/.gh_repo.json" -w "%{http_code}" -H "Authorization: token ${GITHUB_TOKEN}" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" -X POST https://api.github.com/user/repos -d "${PAYLOAD_PUB}")
fi
if [ "$HTTP_CODE" != "201" ] && [ "$HTTP_CODE" != "422" ]; then
  echo "ERROR: GitHub repo creation failed (HTTP $HTTP_CODE)" | tee "${OUT_DIR}/error_log.txt"
  cat "$HOME/.gh_repo.json" | tee -a "${OUT_DIR}/error_log.txt" 2>/dev/null || true
  exit 1
fi

git init -b main
git add .
git commit -m "Pricelyx v1.0.0.63 release" || true
git remote remove origin 2>/dev/null || true
git remote add origin "https://${GH_USER}:${GITHUB_TOKEN}@github.com/${GH_USER}/${REPO_NAME}.git"
git push -u origin main -f

echo "Waiting for GitHub Actions build..."
sleep 12

while true; do
  RUN_JSON=$(curl -s -H "Authorization: token ${GITHUB_TOKEN}" "https://api.github.com/repos/${GH_USER}/${REPO_NAME}/actions/runs?per_page=1")
  STATUS=$(echo "$RUN_JSON" | python3 -c "import sys,json; r=json.load(sys.stdin)['workflow_runs'][0]; print(r['status'])")
  CONCLUSION=$(echo "$RUN_JSON" | python3 -c "import sys,json; r=json.load(sys.stdin)['workflow_runs'][0]; print(r.get('conclusion') or '')")
  RUN_ID=$(echo "$RUN_JSON" | python3 -c "import sys,json; r=json.load(sys.stdin)['workflow_runs'][0]; print(r['id'])")

  echo "Build status: ${STATUS} (${CONCLUSION})"
  if [ "$STATUS" = "completed" ]; then
    if [ "$CONCLUSION" = "success" ]; then
      ART_URL=$(curl -s -H "Authorization: token ${GITHUB_TOKEN}" "https://api.github.com/repos/${GH_USER}/${REPO_NAME}/actions/runs/${RUN_ID}/artifacts" | python3 -c "import sys,json; print(json.load(sys.stdin)['artifacts'][0]['archive_download_url'])")
      curl -L -H "Authorization: token ${GITHUB_TOKEN}" "$ART_URL" -o "${OUT_DIR}/${APP_FOLDER}.zip"
      unzip -o "${OUT_DIR}/${APP_FOLDER}.zip" -d "${OUT_DIR}/"
      echo "SUCCESS: Signed APK saved in ${OUT_DIR}/"
      exit 0
    else
      LOG_URL="https://api.github.com/repos/${GH_USER}/${REPO_NAME}/actions/runs/${RUN_ID}/logs"
      curl -sL -H "Authorization: token ${GITHUB_TOKEN}" "$LOG_URL" -o "$HOME/.pv_build_logs.zip"
      rm -rf $HOME/.pv_logs && mkdir -p $HOME/.pv_logs
      unzip -oq "$HOME/.pv_build_logs.zip" -d $HOME/.pv_logs || true
      cat $HOME/.pv_logs/build/*.txt $HOME/.pv_logs/*.txt 2>/dev/null > "${OUT_DIR}/error_log.txt" || true
      echo "FAILED: Single error log saved to ${OUT_DIR}/error_log.txt"
      grep -i -C 2 -E "error:|exception|failed" "${OUT_DIR}/error_log.txt" | tail -n 25 || true
      exit 1
    fi
  fi
  sleep 15
done
