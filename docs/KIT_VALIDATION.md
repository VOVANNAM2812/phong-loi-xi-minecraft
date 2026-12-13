# Reference kit validation — 2026-12-13

This report covers the handoff kit, not a playable mod.

- Five original video files were compared by raster dimensions, frame rate, duration and
  container size. Overview frames from all five were visually inspected.
- V02 landscape orientation correction was visually verified on overview and essential sheets.
- 41 curated stills were decoded from original files after validating source SHA-256.
- Extracted still SHA-256, dimensions and JPEG decoding were checked against frames.json.
- Five contact sheets were decoded successfully; essential.jpg was visually inspected.
- All 27 Markdown relative links present before this report resolved locally.
- JSON manifests parsed successfully; no original MP4 or soundtrack was packaged.
- Documentation scanned for absolute Windows paths and common GitHub token patterns.
- Extraction script passed Python syntax compilation. Extraction itself completed successfully
  with OpenCV 5.1.0.95 / Pillow 13.0.0.

No mod build, Java tests, gameplay, shaders or performance benchmarks were run, because
this repository currently contains an implementation brief rather than Minecraft source.
Those checks remain NOT RUN in the implementing agent's acceptance gates.
