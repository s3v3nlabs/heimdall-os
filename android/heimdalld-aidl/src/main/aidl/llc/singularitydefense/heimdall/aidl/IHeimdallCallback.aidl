// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.aidl;

/**
 * Phase 2 callback. Phase 1 clients must tolerate the service being absent.
 * The daemon never sends secrets over this interface.
 */
interface IHeimdallCallback {
    void onEvent(String kind, String message);
}
