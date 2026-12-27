# G-BASHWARE Job Manager 1.7.0 for UGS

[Download the latest release](https://github.com/bash-ware/G-BASHWARE-UGS-Job-Manager/releases/latest).

Local incoming-job queue for G-code sent from GcodeMergerSplitter on another computer.

- Open `http://<CNC-PC-IP>:9876/` on a trusted LAN to monitor job progress, estimated time remaining, XYZ positions, feed and spindle speed. See [dashboard setup](docs/INSTALL.md#home-network-dashboard) for optional video from CamerAim 2.4.0 or later.
- Numbered manual run order with Up/Down arrows, Alt+Up/Down shortcuts and drag reordering.
- User-supplied warning alarm on confirmed job completion; any keypress or mouse activity dismisses it. Windows dismissal works even outside UGS. Cancelled or disconnected runs stay silent.
- Clear Next, Running, Paused, Stopped and Finished states; completed history stays below pending work.
- Order and finished states persist. New jobs append; the running job is locked against reordering.
- Load next prepares the next pending job. Starting remains manual; nothing auto-starts after completion.
- Visual toolpath thumbnail replaces the G-code text preview. Click to open a 900 × 800 window with isometric/top views, zoom, pan, fit and optional rapid travel.
- Geometry is loaded asynchronously with the UGS parser; partial previews are labeled.
- Ctrl/Shift selection and **Remove selected**; **Clear queue** removes every entry.
- Compact interface without the heading/search/refresh block or simulator toolbar.
- Removals persist across refresh and restart. G-code files remain on disk and the active UGS job is unaffected.
- Incoming jobs are stored in `~/.ugs-job-manager/incoming/`; resending a job adds a new uniquely named queue file, preserving earlier jobs.
- LAN discovery on UDP 9875 and receiving on HTTP 9876. The LAN upload endpoint remains; URL downloads have been removed.
- Load into UGS, start, reload and unload actions retain the UGS gateway controls.

## Crash recovery

Leave **Autosave** checked to save the queue, loaded and interrupted jobs, the current AutoLeveler map, and the latest reported machine state. On startup, choose **Restore** to reload the saved queue, job and map in one step.

Job Manager opens AutoLeveler when a map is saved and the installed UGS build supports it. The recovered map loads with compensation off. **View checkpoint** shows reported coordinates and the last sent and acknowledged commands for an interrupted job.

## Local preview

Run `./preview.ps1` (or `preview.bat`). The preview uses a simulated machine and an isolated data folder under `.verify/preview-home`, seeded with three example jobs. It uses HTTP 19876 and UDP 19875 so it can run alongside the installed plugin. Queue state in the preview is separate from the installed plugin.

## Build

Run `./build.ps1` to create the NBM module; `./package.ps1` prepares the distribution. See `docs/INSTALL.md` for installation.
