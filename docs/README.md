# HMCL Video Wallpaper Fork (AI-Assisted)

> ⚠️ **Unofficial fork:** This project is not affiliated with or endorsed by the HMCL-dev team.

This is a personal, unofficial fork of [HMCL](https://github.com/HMCL-dev/HMCL) with video wallpaper support. Modifications were made with the assistance of AI.

## Disclaimer

- **AI-assisted:** Changes were generated or organized with AI assistance.
- **No maintenance guarantee:** No guarantee of ongoing updates or compatibility fixes.
- **Do not report bugs:** Please do not open issues or submit bug reports. Problems may be ignored.
- **Use at your own risk:** Provided "AS IS", without warranty of any kind.

## License

Inherits the original HMCL license: **GPLv3 with additional terms**. See the `LICENSE` file in the repository root.




## Usage

### Requirements

- **Java 17 or newer**. Verify with:

```bat
java -version
```

You should see `17.x`, `21.x` or later. If it prints `1.8.0`, install a newer JDK first.

### Start the launcher

Place the jar in any folder and run it from a command prompt:

```bat
cd /d "D:\path\to\the\folder"
java -jar "HMCL-3.18-video-wallpaper.jar"
```

On first launch the launcher downloads JavaFX (including the added `javafx.media` module), so it needs access to Maven Central.

### Put the video in place

The video **must** be named `background.mp4` (or `background.m4v`) and must be placed directly inside the launcher data directory `.hmcl`:

```
<launcher folder>\
├─ HMCL-3.18-video-wallpaper.jar
└─ .hmcl\
   └─ background.mp4      <-- the wallpaper video
```

- `.hmcl` is a hidden folder created on the first launch. When using `HMCLauncher.exe`, it sits next to the exe.
- The file name cannot be changed. `wallpaper.mp4`, `cat.mp4` etc. are ignored.
- On Windows the folder is hidden by default; enable "View → Hidden items" or type the path into the address bar.
- After placing the file, **fully exit and restart** the launcher.

To revert to the normal image/theme wallpaper, delete `.hmcl\background.mp4` and restart.

### Supported video formats

| Item | Supported | Not supported |
| --- | --- | --- |
| Container | `.mp4`, `.m4v` | `.mkv`, `.avi`, `.mov` (ProRes), `.webm` |
| Video codec | H.264 / AVC, 8-bit `yuv420p` | H.265 / HEVC, AV1, VP9, 10-bit H.264 |
| Audio codec | AAC, MP3, or no audio track | AC3, DTS, FLAC, etc. |

Check an existing file with:

```bat
ffmpeg -i "background.mp4"
```

It is directly usable when the output shows `Video: h264 ... yuv420p` and `Audio: aac` (or no audio stream at all).

### Converting MKV to MP4

If the file is already H.264 + AAC, remux it (fast, no quality loss):

```bat
ffmpeg -i "input.mkv" -c copy -movflags +faststart "background.mp4"
```

Otherwise transcode, and downscale to 1080p to reduce decoding cost:

```bat
ffmpeg -i "input.mkv" -an -vf "scale=-2:1080" -c:v libx264 -preset medium -crf 20 -pix_fmt yuv420p -movflags +faststart "background.mp4"
```

`-an` drops the audio track; the wallpaper is muted anyway and the file gets smaller.

### Notes

- The video is muted, loops forever, and is center-cropped to cover the whole window (`background-size: cover`), recalculated live while resizing.
- Playback pauses automatically when the window is minimized and resumes when restored.
- If the file is missing, corrupted, or `javafx.media` is unavailable, the launcher falls back to the normal image background instead of failing.
- 1080p and a few dozen MB is the sweet spot; 4K 60 fps noticeably increases CPU/GPU usage and power draw.
- On Linux, JavaFX Media requires GStreamer with `gst-libav` for H.264; without it the launcher silently falls back to the image background.
- `Signature is missing` in the log and the Nightly/unofficial-build notice are expected, because this build is not officially signed.




<!-- #BEGIN BLOCK -->
<!-- #PROPERTY NAME=TITLE -->
<div align="center">
    <img src="/HMCL/src/main/resources/assets/img/icon@8x.png" alt="HMCL Logo" width="64"/>
</div>

<h1 align="center">Hello Minecraft! Launcher</h1>
<!-- #END BLOCK -->

<!-- #BEGIN BLOCK -->
<!-- #PROPERTY NAME=BADGES -->
<div align="center">

[![GitHub](https://img.shields.io/badge/GitHub-repo-blue?style=flat-square&logo=github)](https://github.com/HMCL-dev/HMCL)
[![CNB](https://img.shields.io/badge/CNB-mirror-ff6200?style=flat-square&logo=cloudnativebuild)](https://cnb.cool/HMCL-dev/HMCL)
[![Gitee](https://img.shields.io/badge/Gitee-mirror-c71d23?style=flat-square&logo=gitee)](https://gitee.com/huanghongxun/HMCL)

[![QQ Group](https://img.shields.io/badge/QQ-gray?style=flat-square&logo=qq&logoColor=ffffff)](https://docs.hmcl.net/groups.html)
[![Discord](https://img.shields.io/badge/Discord-gray?style=flat-square&logo=discord)](https://discord.gg/jVvC7HfM6U)
[![Bilibili](https://img.shields.io/badge/Bilibili-gray?style=flat-square&logo=bilibili)](https://space.bilibili.com/20314891)

</div>
<!-- #END BLOCK -->

---

<!-- #BEGIN LANGUAGE_SWITCHER -->
**English** (**Standard**, [uʍoᗡ ǝpᴉsd∩](README_en_Qabs.md)) | 中文 ([简体](README_zh_Hans.md), [繁體](README_zh_Hant.md), [文言](README_lzh.md)) | [日本語](README_ja.md) | [español](README_es.md) | [Deutsch](README_de.md) | [русский](README_ru.md) | [українська](README_uk.md)
<!-- #END LANGUAGE_SWITCHER -->

## Introduction

HMCL is an open-source, cross-platform Minecraft launcher that supports Mod Management, Game Customizing, ModLoader Installing (Forge, NeoForge, Cleanroom, Fabric, Legacy Fabric, Quilt, LiteLoader, and OptiFine), Modpack Creating, UI Customization, and more.

HMCL has amazing cross-platform capabilities. Not only does it run on different operating systems like Windows, Linux, macOS, and FreeBSD, but it also supports various CPU architectures such as x86, ARM, RISC-V, MIPS, and LoongArch. You can easily enjoy Minecraft across different platforms through HMCL.

For systems and CPU architectures supported by HMCL, please refer to [this table](PLATFORM.md).

## Download

You can download HMCL from the following sources:

- [HMCL Official Website](https://hmcl.huangyuhui.net/download)
- [GitHub Release](https://github.com/HMCL-dev/HMCL/releases)
- [CNB Release](https://cnb.cool/HMCL-dev/HMCL/-/releases)

## Contributing

HMCL is a community-driven open-source project, and everyone is welcome to contribute code or provide suggestions.

You can contribute to HMCL development in the following ways:

- Report bugs or request features by [creating an issue](https://github.com/HMCL-dev/HMCL/issues/new/choose) on GitHub.
- Contribute code by forking the repository on GitHub and [submitting a pull request](https://github.com/HMCL-dev/HMCL/compare).

Before contributing, please read the [Contributing Guide](./Contributing.md), which includes the following:

- [How to build and run HMCL from source](./Contributing.md#build-hmcl)
- [Adjusting HMCL behavior using debug options](./Contributing.md#debug-options)

## Contributors

Since 2015, more than 150 contributors have participated in HMCL. Thank you for your hard work!

[![Contributors](https://contrib.rocks/image?repo=HMCL-dev/HMCL&max=200)](https://github.com/HMCL-dev/HMCL/graphs/contributors)

## License

The software is distributed under [GPLv3](https://www.gnu.org/licenses/gpl-3.0.html) license with the following additional terms:

### Additional terms under GPLv3 Section 7

1. When you distribute a modified version of the software, you must change the software name or the version number in a reasonable way in order to distinguish it from the original version. (Under [GPLv3, 7(c)](https://github.com/HMCL-dev/HMCL/blob/11820e31a85d8989e41d97476712b07e7094b190/LICENSE#L372-L374))

   The software name and the version number can be edited [here](https://github.com/HMCL-dev/HMCL/blob/86529c6f15b3be54ed8d89ece47566cf57f43eb7/HMCL/src/main/java/org/jackhuang/hmcl/Metadata.java#L36-L38).

2. You must not remove the copyright declaration displayed in the software. (Under [GPLv3, 7(b)](https://github.com/HMCL-dev/HMCL/blob/11820e31a85d8989e41d97476712b07e7094b190/LICENSE#L368-L370))
