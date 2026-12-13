# Camera changes on fuxi (crDroid 17)

This file describes the camera configuration that is actually shipped now.

## Selected configuration

The stable feature set is used:

- patches `0009`-`0028`, `0030` (normal-video EIS toggle) and `0033`
  (QR scanning without Xiaomi Scanner);
- `0015` skipped because Dolby Vision works on fuxi;
- `0022` skipped because it needs a fuxi Crisp profile;
- `0029`, `0031`, `0032` (50MP RAW/DNG experiments) removed. `0033` is
  unrelated to that series.

The 50MP RAW experiment is not part of this build. Stock RAW behavior is
unchanged: use the normal 12.5MP RAW mode. The removed patches are still in
the git history (`e7f129c`) and in `/tmp/opencode/patches-new/` if the 50MP
RAW work is ever resumed.

## Current APK

| Item | Value |
| --- | --- |
| File | `camera-test/apks/MiuiCamera-stable-eistoggle-qr.apk` |
| sha256 | `c1a9e6f58d2c45687999ec76654ea07e6b49084233f314807fc9f50cf2ad6b75` |
| Vendor commit | `10e7fe2` in `vendor/xiaomi/fuxi-miuicamera`, branch `a17` |
| Base | stock MiuiCamera 6.4.000430.0 |
| Signature | platform |

The APK is built from the stable set plus `0033` (QR without Scanner).
EIS toggle behavior was confirmed earlier with the same `0030` patch: the
icon stays visible, EIS off falls back to OIS, EIS on uses EIS. The QR
toggle and scanning still need an on-device check.

## Current OTA

| Item | Value |
| --- | --- |
| File | `out/target/product/fuxi/crDroidAndroid-17.0-20261214-fuxi-v13.2.zip` |
| sha256 | `6db12a2f808b281968d7e1a3dd576ec51ef91b9ce99650523774f814462317d0` |
| Built | 2026-12-14 00:27 |
| Camera APK inside | Same code as `MiuiCamera-stable-eistoggle-qr.apk` (the four changed dex files match byte-for-byte; the build re-signs and re-aligns it). |

This build carries the QR camera patch (`0033`), the gralloc dma-buf
heaps fix (`090e275` in `sm8550-common`), the Auto HBM brightness restore
fix (`d357683` in `fuxi`), the charger blank-state worker
(`b52f98a6edb7` in the kernel), and the qteeconnector/TUI removal
(`7e02a49` in `sm8550-common`, `d6bd4b8` in the vendor repo).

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
| 0019 | Keep Video HDR and Log mutually exclusive and preserve the setting. | Working, tested earlier. |
| 0020 | Add a toggle to always apply HDR when On. | Working, tested earlier. |
| 0021 | Allow 4K 30fps Video Bokeh on rear cameras. | Working, tested earlier. |
| 0023 | Make the front screen flash full-screen bright white. | Working, tested earlier. |
| 0024 | Hide ShootSteady Pro on fuxi. | Working, tested earlier. |
| 0025 | Allow 4K 60fps with video effects in Pro mode. | Working, tested earlier. |
| 0026 | Use the video operation mode instead of FOVC on fuxi. | Working, tested earlier. |
| 0027 | Apply Pro video EIS changes in place. | Working, tested earlier. |
| 0028 | Force camera close when the old module is released. | Working, tested earlier. |
| 0030 | Add the normal-video EIS toggle (icon stays visible, off=OIS, on=EIS). | Working, confirmed on device. |
| 0033 | Open QR codes without Xiaomi Scanner (Wi-Fi save dialog, link or share sheet). | Built; on-device QR check pending. |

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

## Vendor tree (`vendor/xiaomi/fuxi-miuicamera`, branch `a17`)

- `396295c` rebuild MiuiCamera with HDR and 8K30 patches.
- `81b3714` rebuild MiuiCamera with the new camera feature patches.
- `52040cc` rebuild MiuiCamera with the Pro video EIS fix and 4K60 effects.
- `c30add0` rebuild MiuiCamera with the normal-video EIS toggle (stable set).
- `10e7fe2` rebuild MiuiCamera with QR scanning without Xiaomi Scanner (`0033`).

## Known issues

- **50MP RAW/DNG is not supported in this build.** This is the stock RAW
  behavior; the experimental patches that enabled it were removed. The
  earlier 0-byte DNG problem belonged to that experiment and does not apply
  to the stable APK.
- **Crisp low-light selfies** are not implemented.
- **QR scanning without Scanner** is built but not yet confirmed on device.
- **Kernel/KernelSU-Next/SUSFS** work lives on a separate branch and is not
  part of this camera series.
- Dolby Vision was kept; patches `0015` and `0022` remain skipped.

## Test artifacts

Older APKs (`rawfix5`, `rawfix6`, `dngfix-experimental`, `rawdebug*`) are
kept in `camera-test/apks/` for reference. They are not the shipped build.
The current stable APK is `MiuiCamera-stable-eistoggle-qr.apk`.
