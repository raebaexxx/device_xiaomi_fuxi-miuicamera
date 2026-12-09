# Camera changes on fuxi (crDroid 17)

This file is a snapshot of the camera work done on top of the stock
MiuiCamera 6.4.000430.0 APK. It is meant to make it easy to keep or drop
individual features.

## Current test artifacts

All APKs are saved in `camera-test/apks/` with these names:

| APK | sha256 | What it is |
| --- | --- | --- |
| `MiuiCamera-eisfix-baseline.apk` | `2994b12003202d616a8083c222ae9991ecd19ffbe2660d06f083cddb49e64b3f` | Vendor baseline: Pro video EIS/4K60 fixes, no normal-video EIS toggle, no 50MP RAW fixes. |
| `MiuiCamera-rawfix5.apk` | `a1a982942dd7ac57605a1a4576b7ec5fe7e2b4e5ec8ee2f4963ea818e7c9974a` | EIS toggle + 50MP RAW attempt; EIS icon disappeared, RAW reverted to JPEG. |
| `MiuiCamera-rawfix6-clean.apk` | `8bc095d68cc96ebe760eca8729673770e90a0aba7c822962d26368a386b75966` | EIS toggle works (icon stays, off=OIS/on=EIS), 50MP RAW stays selected, DNG is 0 bytes, full 50MP JPEG is only a 1440x1080 preview. |
| `MiuiCamera-dngfix-experimental.apk` | `776366143aebb207aa9934bc0fb7e10f88fcf6c189c91aee148da0536183a7cb` | rawfix6 + experimental 50MP DNG size fix + RAWDEBUG logging. DNG fix not verified yet. |
| `MiuiCamera-rawdebug2.apk` | `1293a020a543dc28f984d66b8b61fc9b9be0250ddff9842da84b8613e82e7a27` | Debug build with RAWDEBUG logs; DNG still 0 bytes. |
| `MiuiCamera-rawdebug-crash.apk` | `3d951e17a9cde420d3cc6f5834a5f167e2a090bff07e2787ad58fc5b75ff3d2c` | Bad debug build; crashes when opening Pro photo because of a wrong `Log.d` signature. Kept only for reference. |

OTAs in `out/target/product/fuxi/`:

| OTA | sha256 | Contains |
| --- | --- | --- |
| `crDroidAndroid-17.0-20261209-fuxi-v13.2-eistoggle-rawfix4-test.zip` | `556927ada04b07579c5c3d59c1232d19e2d49c81d5ad2b5ee4b531d3906d98a7` | rawfix4; EIS icon bug and RAW revert. |
| `crDroidAndroid-17.0-20261210-fuxi-v13.2-eistoggle-rawfix5-test.zip` | `81106b266551a7c9c18c4f49193afb30fd78d70b4d07da22fe76210b46009f1b` | rawfix5; EIS icon bug and RAW revert. |
| `crDroidAndroid-17.0-20261210-fuxi-v13.2-eistoggle-rawfix6-test.zip` | `1dd7b7326f4bbc2a4892d71ca3a4862ceab563cfdcebb089b1f91f924404541d` | rawfix6 clean; EIS toggle works, 50MP RAW stays selected, DNG still 0 bytes. |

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
| 0029 | Allow 50MP RAW in Pro photo: ignore the forced-JPEG flag for non-200MP ultra pixel modes. | Partially working. RAW stays selected only together with 0031. |
| 0030 | Add the normal-video EIS toggle (icon stays visible, off=OIS, on=EIS). | Working, confirmed by logs on device. |
| 0031 | Keep 50MP RAW selected: skip the 200MP-only RAW-to-JPEG reset for REARx5. | Working, confirmed on device. |
| 0032 | Write 50MP DNGs with the ultra pixel array size (8192x6144) instead of the 4096x3072 sensor array. | Experimental, not verified on device. |

## Device tree changes (`device/xiaomi/fuxi`, branch `crdroid_a17`)

- `93d6b5a` fuxi: port nuwa camera tuning.
- `7e631bf` fuxi: drop built-in GApps (ROM ships without GApps; NikGapps is flashed separately).
- `2127d3b` fuxi: allow SAT lens switching in 4K30 and 1080p60 (`videoSATSupportedRange=0x1F`).
- `7e279f2` fuxi: stop overriding the stock product identity (fingerprint `fuxi`, no BuildDesc overrides).

## Vendor tree (`vendor/xiaomi/fuxi-miuicamera`, branch `a17`)

- `396295c` rebuild MiuiCamera with HDR and 8K30 patches.
- `81b3714` rebuild MiuiCamera with the new camera feature patches.
- `52040cc` rebuild MiuiCamera with the Pro video EIS fix and 4K60 effects.
- The vendor `.part*` files still contain the baseline `MiuiCamera-eisfix-baseline.apk` (`2994b120...`). The rawfix5/rawfix6/dngfix APKs are not committed to the vendor repo; they are kept in `camera-test/apks/`.

## Known issues

- **50MP DNG is 0 bytes in rawfix6.** `DngCreator` rejects the 8192x6144 raw because the camera reports a 4096x3072 sensor array. Patch 0032 attempts to fix this by passing a modified `CameraCharacteristics`; it is not verified yet.
- **Full 50MP JPEG is not saved.** The gallery gets only a 1440x1080 preview JPEG (about 158 KB). The full 8192x6144 JPEG save path is still missing.
- **Crisp low-light selfies** are not implemented.
- **Kernel/KernelSU-Next/SUSFS** work lives on a separate branch and is not part of this camera series.
- Dolby Vision was kept; patches 0015 and 0022 were intentionally skipped (0015 because Dolby works, 0022 because it needs a fuxi Crisp profile).

## Suggested keep/remove options

1. **Keep only stable camera features:** patches 0009-0028 plus 0030 (EIS toggle). Drop 0029/0031/0032 and keep the baseline APK. This gives the previous stable camera with the EIS toggle.
2. **Keep EIS toggle and 50MP RAW selection:** patches 0009-0031. Drop 0032 (experimental DNG writer). 50MP RAW stays selected, but the DNG is still 0 bytes until 0032 is verified.
3. **Keep everything:** 0009-0032. Requires verifying the 50MP DNG on device and then fixing the full 50MP JPEG save.
