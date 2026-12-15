# Camera changes on fuxi (crDroid 17)

This file describes the camera configuration that is actually shipped now.

## Selected configuration

The stable feature set is used:

- patches `0009`-`0028`, `0030` (normal-video EIS toggle), `0033`
  (hardened QR scanning without Xiaomi Scanner) and `0034` (show the
  auto-night indicator for every auto-night capture);
- `0015` skipped because Dolby Vision works on fuxi;
- `0022` skipped because it needs a fuxi Crisp profile;
- `0029`, `0031`, `0032` (50MP RAW/DNG experiments) removed. `0033` and
  `0034` are unrelated to that series.

The 50MP RAW experiment is not part of this build. Stock RAW behavior is
unchanged: use the normal 12.5MP RAW mode. The removed patches are still in
the git history (`e7f129c`) and in `/tmp/opencode/patches-new/` if the 50MP
RAW work is ever resumed.

## Current APK

| Item | Value |
| --- | --- |
| File | `camera-test/apks/MiuiCamera-stable-20261215.apk` |
| sha256 | `f8782dd09d60e112a5e59e482f1b0046482805a6cb3e8f58e3e110004c547027` |
| Vendor commit | `a0e325c` in `vendor/xiaomi/fuxi-miuicamera`, branch `a17` |
| Base | stock MiuiCamera 6.4.000430.0 |
| Signature | platform |

The APK is built from the stable set with the updated `0019` (HLG HDR
and Log Video mutual exclusion), `0023` (reset the front-screen-flash
state on lifecycle transitions), `0033` (hardened QR handling) and the
new `0034` (night indicator for every auto-night capture). The `0019`
HLG block now initializes `v4` to `0` before the `BasePreferenceFragment`
check; without it the verifier rejected `A3/J0` and the preview never
started. The fixed APK was checked on device: preview frames arrive and
the blur cover is dismissed. EIS toggle behavior was confirmed earlier
with the same `0030` patch: the icon stays visible, EIS off falls back
to OIS, EIS on uses EIS. The QR scan, HLG/Log mutex, front-flash reset
and night-indicator changes still need an on-device check.

## Current OTA

| Item | Value |
| --- | --- |
| File | `out/target/product/fuxi/crDroidAndroid-17.0-20261215-fuxi-v13.2.zip` |
| sha256 | `4b38e86b00f661022dfbb8d94cf6c88e27b3087ce3c1ab3677a092421b740e5b` |
| Built | 2026-12-15 13:05 |
| Camera APK inside | Same code as the fixed `MiuiCamera-stable-20261215.apk` (all seven `classes*.dex` entries match byte-for-byte; the build re-signs and re-aligns it with the platform key). |

This build carries the fixed camera APK (`f8782dd0…`), including the
`0019` HLG verifier fix so the preview starts, plus the updated camera
patches (`0019`, `0023`, `0033`, `0034`), the earlier QR camera patch
(`0033`), the tele
auto-night threshold change (`375`), the gralloc dma-buf heaps fix
(`090e275` in `sm8550-common`), the Auto HBM brightness restore fix
(`d357683` in `fuxi`), the charger blank-state worker
(`b52f98a6edb7` in the kernel), the qteeconnector/TUI removal
(`7e02a49` in `sm8550-common`, `d6bd4b8` in the vendor repo), the
SUSFS UID-filter race fix (`fcdc7137e342` in the kernel), the three
dataipa rmnet fixes (`6df90d2`, `cd5f9dc`, `4d3b3ae` in the modules
repo) and the camera-kernel ICP secure-frame flush fix (`c11ae7d` in
the modules repo).

## Patches in `device/xiaomi/fuxi-miuicamera/patches`

| Patch | What it does | Status |
| --- | --- | --- |
| 0009 | Show HDR on option in photo mode. | Working, tested earlier. |
| 0010 | Keep the HDR setting across app restarts. | Working, tested earlier. |
| 0011 | Allow 8K 30fps video. | Working, tested earlier. |
| 0012 | Show the auto night moon icon on the front camera. | Working, tested earlier. |
| 0013 | Allow 2K 30fps front video. | Working, tested earlier. |
| 0014 | Allow 3.2K 30fps front video. | Working, tested earlier. |
| 0016 | Unlock Log video across rear lenses and Video/Pro modes. | Working, tested earlier. |
| 0017 | Unlock 1/8000s Pro shutter in Fastshot and Movie modes. | Working, tested earlier. |
| 0018 | Keep video resolution when HDR lowers the frame rate. | Working, tested earlier. |
| 0019 | Keep Video HDR (including HLG) and Log mutually exclusive and preserve the setting. | Updated; on-device check pending. |
| 0020 | Add a toggle to always apply HDR when On. | Working, tested earlier. |
| 0021 | Allow 4K 30fps Video Bokeh on rear cameras. | Working, tested earlier. |
| 0023 | Make the front screen flash full-screen bright white and reset its state on lifecycle transitions. | Updated; on-device check pending. |
| 0024 | Hide ShootSteady Pro on fuxi. | Working, tested earlier. |
| 0025 | Allow 4K 60fps with video effects in Pro mode. | Working, tested earlier. |
| 0026 | Use the video operation mode instead of FOVC on fuxi. | Working, tested earlier. |
| 0027 | Apply Pro video EIS changes in place. | Working, tested earlier. |
| 0028 | Force camera close when the old module is released. | Working, tested earlier. |
| 0030 | Add the normal-video EIS toggle (icon stays visible, off=OIS, on=EIS). | Working, confirmed on device. |
| 0033 | Open QR codes without Xiaomi Scanner (Wi-Fi save dialog, allowlisted links or share sheet) with hardened parsing. | Built; on-device QR check pending. |
| 0034 | Show the night indicator for every auto-night capture (clamped to at least 1s). | Built; on-device check pending. |

The Java source for the QR result helper in `0033` is kept in
`patches/src/com/android/camera/qrcode/QrCodeResult.java`.

Skipped on purpose: `0015` (Dolby Vision works), `0022` (needs a fuxi Crisp
profile).

Removed from the stable set: `0029`, `0031`, `0032` (50MP RAW/DNG). They
are not applied to the shipped APK.

## Device tree changes (`device/xiaomi/fuxi`, branch `crdroid_a17`)

- `93d6b5a` fuxi: port nuwa camera tuning.
- `7e631bf` fuxi: drop built-in GApps (ROM ships without GApps; NikGapps is flashed separately).
- `2127d3b` fuxi: allow SAT lens switching in 4K30 and 1080p60 (`videoSATSupportedRange=0x1F`).
- `7e279f2` fuxi: stop overriding the stock product identity (fingerprint `fuxi`, no BuildDesc overrides).
- `4652425` fuxi: let auto night trigger earlier on the tele camera.

## Vendor tree (`vendor/xiaomi/fuxi-miuicamera`, branch `a17`)

- `396295c` rebuild MiuiCamera with HDR and 8K30 patches.
- `81b3714` rebuild MiuiCamera with the new camera feature patches.
- `52040cc` rebuild MiuiCamera with the Pro video EIS fix and 4K60 effects.
- `c30add0` rebuild MiuiCamera with the normal-video EIS toggle (stable set).
- `10e7fe2` rebuild MiuiCamera with QR scanning without Xiaomi Scanner (`0033`).
- `a6e1724` rebuild MiuiCamera with hardened QR and the updated camera fixes (`0019`, `0023`, `0033`, `0034`).

## Known issues

- **50MP RAW/DNG is not supported in this build.** This is the stock RAW
  behavior; the experimental patches that enabled it were removed. The
  earlier 0-byte DNG problem belonged to that experiment and does not apply
  to the stable APK.
- **Crisp low-light selfies** are not implemented.
- **QR scanning without Scanner** is built but not yet confirmed on device.
- The updated `0019` (HLG/Log mutex), `0023` (front-flash reset) and
  `0034` (auto-night indicator) changes are built but not yet confirmed
  on device.
- **Kernel/KernelSU-Next/SUSFS** work lives on a separate branch and is not
  part of this camera series.
- Dolby Vision was kept; patches `0015` and `0022` remain skipped.

## Test artifacts

Older APKs (`rawfix5`, `rawfix6`, `dngfix-experimental`, `rawdebug*`,
`MiuiCamera-stable-eistoggle-qr.apk`) are kept in `camera-test/apks/` for
reference. They are not the shipped build.
The current stable APK is `MiuiCamera-stable-20261215.apk`.
