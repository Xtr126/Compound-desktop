# Compound-desktop

Shared Android desktop and virtual-display library module extracted from [Compound](https://github.com/Xtr126/Compound) for reuse by standalone Compound and [XtMapper](https://github.com/Xtr126/XtMapper).

## Contents

- `CompoundDesktopActivity` and Compose taskbar / Start menu / appearance & configure dialogs
- `DesktopWindowController`, `DesktopWindowState`, `VirtualDisplayHelper`, and `DesktopWindowHostDelegate` hooks
- `xtr.compound.IRemoteService` AIDL interface, `RemoteService`, `RootRemoteService`, and `RemoteServiceHelper` (with pluggable `ExternalServiceBackend` support)
- `hidden-api/` compile-only framework stubs (`namespace = "xtr.compound.hiddenapi"`)

## Requirements

- Android 12 (API 31) or newer (`minSdk = 31`, `compileSdk = 37`)
- Root, Shizuku, system-app privileges, or a host-supplied `ExternalServiceBackend`
