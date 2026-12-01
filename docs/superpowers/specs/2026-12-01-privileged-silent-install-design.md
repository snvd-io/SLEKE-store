# Privileged silent install

Date: 2026-12-01
Scope: SLEKE store app

## Intent

The ROM ships the `vanilla` store in `/system/priv-app` and grants it `INSTALL_PACKAGES`. The platform then installs through a `PackageInstaller` session without asking the user. The app does not know it holds the permission, so it still behaves like an ordinary app:

- `AppInstaller.canInstallSilently` returns false for a new install, for a package the store neither installed nor owns, and below Android 12. Auto-update only notifies for those packages.
- `PermissionProvider` treats "Install unknown apps" as ungranted until the user enables it, and blocks installs until then.

## Goals

- With `INSTALL_PACKAGES` granted and the session installer selected, auto-update installs every package the platform will install without a prompt.
- With `INSTALL_PACKAGES` granted, the app does not ask for "Install unknown apps".
- Without the permission, behaviour is unchanged.

## Non-goals

- Silent uninstall. The app does not request `DELETE_PACKAGES`.
- Changing how the native, root, Shizuku, Aurora service, App Manager or microG installers report silent support.
- The ROM allowlist, which lives in the ROM build.
- Waiving the storage permission that apps with OBB files need.

## Platform rule

From `PackageInstallerSession.computeUserActionRequirement` on `android14-release`, for an installer that holds `INSTALL_PACKAGES` and does not require user action:

- If update ownership is enforced, the package has an update owner, and that owner is another installer, the user is prompted.
- Otherwise there is no prompt. The installer of record and the target SDK level do not matter.

Update ownership exists from Android 14.

## Approaches

1. **Check the granted permission at runtime (chosen).** One check covers the ROM build and leaves a sideloaded copy of the same APK behaving as before, because the platform only grants the permission to a privileged app.
2. **Gate on the build flavour.** The ROM ships `vanilla`, which is also the sideload build, so the flavour says nothing about what was granted.
3. **Always attempt a silent install and react to the prompt.** Auto-update would download apps it cannot install and surface confirmation dialogs from the background.

## Design

- `PackageUtil.hasInstallPackagesPermission` reports whether the permission is granted.
- `PrivilegedInstallPolicy` holds the two decisions as plain functions, so they run in JVM unit tests:
  - Installing is permitted when the permission is granted or "Install unknown apps" is enabled.
  - A privileged install is silent unless the package is installed, the device runs Android 14 or later, and another package is its update owner.
- `AppInstaller.canInstallSilently` uses the second decision for the session installer when the permission is granted.
- `PermissionProvider.isGranted(INSTALL_UNKNOWN_APPS)` uses the first. Onboarding, the permission rationale screen, app details and the microG screens all read it.

The update owner is read from `updateOwnerPackageName` alone. The existing helper falls back to the installer of record, which the platform ignores for a privileged installer.

## Behaviour change to expect

On a ROM device with auto-update set to check and install, preinstalled apps that no store owns are now updated automatically. The store's own update is still excluded by `UpdateWorker`.

## Verification

- Unit tests for both decisions.
- On a ROM device, still to be done: onboarding shows the installer permission as granted, a new install shows no prompt, auto-update updates an app the store did not install, and an app owned by another store is offered as a notification.
