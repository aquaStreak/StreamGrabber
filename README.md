# StreamGrabber

Minimalist AMOLED black Android utility built with Kotlin, XML, and Material 3 to parse HTTP requests captured by PCAPdroid (or raw `.m3u8` URLs) and dispatch `yt-dlp` downloads to Termux via `RUN_COMMAND`.

## Features
- Parses PCAPdroid HTTP request blocks (`GET`, `Host`, `Referer`, `Origin`, `X-Requested-With`, `Accept-Language`, `User-Agent`) and raw `.m3u8` URLs
- Live command preview, **Paste**, **Clear**, and custom output filename (`%(ext)s`)
- Dispatches to Termux via `RUN_COMMAND` with a clipboard + Termux launch fallback if Android blocks service starts
- Pure-black AMOLED Material 3 UI with adaptive vector launcher icon

## Setup
1. Build and install in AndroidIDE / Android Code Studio.
2. In Termux, enable external apps (`allow-external-apps = true` in `~/.termux/termux.properties`) and run `termux-reload-settings`.
3. Install `yt-dlp` and `ffmpeg` in Termux and allow Termux **Run commands** permission.

## Usage
1. Copy the HTTP request block or `.m3u8` URL from PCAPdroid.
2. Open **StreamGrabber**, tap **Paste**, set the filename, and tap **Send to Termux**.

## Notes & AI Disclosure
- Built for personal workflow automation; headers, tokens, and stream endpoints can change.
- Developed with AI-assisted coding and debugging.
