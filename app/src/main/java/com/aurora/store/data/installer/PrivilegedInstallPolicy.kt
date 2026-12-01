/*
 * SPDX-FileCopyrightText: 2026 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.aurora.store.data.installer

import android.os.Build

/**
 * Install decisions that depend on whether the system granted us INSTALL_PACKAGES, which it
 * only does for a privileged app.
 */
internal object PrivilegedInstallPolicy {

    /** Whether we may install at all, with or without a prompt. */
    fun isPermittedToInstall(
        hasInstallPackages: Boolean,
        canRequestPackageInstalls: () -> Boolean
    ): Boolean = hasInstallPackages || canRequestPackageInstalls()

    /**
     * Whether a session install by a holder of INSTALL_PACKAGES goes through without a prompt.
     * Android 14 and later still prompt when another installer owns the package's updates.
     * @param updateOwner Only invoked for an installed package on Android 14 and later
     */
    fun isSilent(
        sdkInt: Int,
        isInstalled: Boolean,
        ownPackageName: String,
        updateOwner: () -> String?
    ): Boolean {
        if (!isInstalled || sdkInt < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return true

        val owner = updateOwner()
        return owner == null || owner == ownPackageName
    }
}
