# G-BASHWARE Job Manager 1.7.0 — Installation

## Requirements

- Universal Gcode Sender (UGS) Platform 2.1.6
- Java 17 or newer

## Install or update

1. Download `G-BASHWARE-Job-Manager-for-UGS-2.1.6.nbm` from the [latest release](https://github.com/bash-ware/G-BASHWARE-UGS-Job-Manager/releases/latest).
2. In UGS, open **Tools → Plugins → Downloaded → Add Plugins** and select the NBM.
3. Install the update and restart UGS when prompted.
4. Open **Window → Plugins → G-BASHWARE Job Manager**.

If you already use the project's NetBeans update center, check for updates in **Tools → Plugins → Updates**.

## Receive and manage jobs

- Send G-code from GcodeMergerSplitter on the other computer over the local network. Discovery uses UDP 9875; the upload receiver uses HTTP 9876. Both computers must be able to reach those ports.
- Received files appear in **Incoming jobs** and are saved in `~/.ugs-job-manager/incoming/`.
- **Load on receive** controls automatic loading into UGS. Double-click a job or choose **Load into UGS** to load manually.
- Use Ctrl/Shift to select several jobs, then **Remove selected**.
- Use **Up / Down**, Alt+Up/Down or drag rows to change the saved order of pending jobs. Running and finished jobs cannot be reordered.
- The first pending job is **Next**. The stream in progress is **Running** (or **Paused**); UGS completion marks it **Finished**. Cancellation/disconnection is treated as stopped work, never as a completed job.
- **Load next** prepares the next pending job; starting each run remains manual.
- **Clear queue** removes every queue entry.
- Queue removals persist across refresh and restart. They preserve files on disk and do not stop or unload an active UGS job. Sending a job again queues it again.
- Select a job to inspect dimensions, tools, feed, spindle and its visual toolpath. Click the thumbnail to open a 900 × 800 preview.
- In the enlarged view, switch between **Isometric** and **Top / XY**, scroll to zoom, drag to pan, or choose **Fit view**. **Rapid travel** shows positioning moves; the default focuses on cutting geometry.
- **Start job** asks for confirmation before streaming.
- The supplied warning alarm plays once when UGS confirms a completed run. Any keypress or mouse activity stops it; on Windows this also works while another app has focus. Pausing, stopping, cancelling or disconnecting does not trigger it. Playback uses your default audio output and existing system volume.

## Recover after an interruption

Leave **Autosave** on to keep the queue, job, and current AutoLeveler map. Choose **Restore** in the startup prompt to reload them. On compatible UGS builds, Job Manager opens AutoLeveler and loads the saved map with compensation off.

**View checkpoint** shows the last reported coordinates, controller state and commands for an unfinished job.

## Home network dashboard

Open Job Manager and visit `http://<CNC-PC-IP>:9876/` from the same trusted network. The dashboard refreshes every second. The activity bar covers the last minute observed by this browser. Blank segments indicate missing samples. Progress and remaining time use UGS row acknowledgements. The controller can still have queued motion.

For video, install CamerAim 2.4.0 or later in the same UGS instance. Start the camera, select a preview rate of at least 5 fps and enable **Share on LAN**. The dashboard requests up to five JPEG frames per second. The web crosshair is a visual aid. Local preview rotation, zoom and freeze do not affect the feed.

The dashboard has no machine controls. The existing Job Manager server also accepts job uploads. Anyone who can reach the port can access its endpoints without a password. Keep the port on the trusted LAN.
