/*
 * SPDX-FileCopyrightText: 2026 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.aurora.store.data.installer

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val OWN = "com.sleke.store"
private const val OTHER = "com.android.vending"
private const val ANDROID_11 = 30
private const val ANDROID_13 = 33
private const val ANDROID_14 = 34

class PrivilegedInstallPolicyTest {

    @Test fun privilegedInstallerNeedsNoUnknownAppsSetting() {
        assertTrue(
            PrivilegedInstallPolicy.isPermittedToInstall(hasInstallPackages = true) { false }
        )
    }

    @Test fun ordinaryInstallerNeedsUnknownAppsSetting() {
        assertFalse(
            PrivilegedInstallPolicy.isPermittedToInstall(hasInstallPackages = false) { false }
        )
        assertTrue(
            PrivilegedInstallPolicy.isPermittedToInstall(hasInstallPackages = false) { true }
        )
    }

    @Test fun newInstallIsSilentWithoutReadingAnUpdateOwner() {
        assertTrue(
            PrivilegedInstallPolicy.isSilent(ANDROID_14, isInstalled = false, OWN) {
                error("A package that is not installed has no install source")
            }
        )
    }

    @Test fun updatesBelowAndroid14AreSilent() {
        listOf(ANDROID_11, ANDROID_13).forEach { sdk ->
            assertTrue(
                PrivilegedInstallPolicy.isSilent(sdk, isInstalled = true, OWN) { OTHER }
            )
        }
    }

    @Test fun updateWithNoOwnerIsSilent() {
        assertTrue(PrivilegedInstallPolicy.isSilent(ANDROID_14, isInstalled = true, OWN) { null })
    }

    @Test fun updateOwnedByThisStoreIsSilent() {
        assertTrue(PrivilegedInstallPolicy.isSilent(ANDROID_14, isInstalled = true, OWN) { OWN })
    }

    @Test fun updateOwnedByAnotherStoreIsNotSilent() {
        assertFalse(
            PrivilegedInstallPolicy.isSilent(ANDROID_14, isInstalled = true, OWN) { OTHER }
        )
    }
}
