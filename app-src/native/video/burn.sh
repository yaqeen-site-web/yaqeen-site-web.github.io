#!/bin/bash
# Burns the Arabic captions into the phone recording Ali sends.
# Usage: burn.sh input.mp4 [output.mp4]   (timings live in captions.ass next to this script)
set -e
IN="${1:?input video}"
OUT="${2:-yaqeen-demo.mp4}"
HERE="$(cd "$(dirname "$0")" && pwd)"
# Keep the phone's own resolution and orientation; just burn the captions in.
ffmpeg -hide_banner -loglevel error -y -i "$IN" \
  -vf "ass=$HERE/captions.ass" \
  -c:v libx264 -preset veryfast -crf 20 -pix_fmt yuv420p -movflags +faststart \
  -c:a aac -b:a 96k "$OUT"
echo "wrote $OUT $(stat -c%s "$OUT") bytes"
