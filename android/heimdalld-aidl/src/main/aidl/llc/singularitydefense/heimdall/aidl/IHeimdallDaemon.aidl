// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.aidl;

import llc.singularitydefense.heimdall.aidl.IHeimdallCallback;

/**
 * Phase 2 privileged integrity service. In Phase 1 this AIDL is a draft:
 * the companion and launcher compile against it but must run without a
 * bound daemon (stock GrapheneOS has no heimdalld).
 *
 * Privileged work stays on the daemon side. Clients request a snapshot
 * or register for events. There is no "run this shell command" method
 * and no path that weakens SELinux.
 */
interface IHeimdallDaemon {
    /** Human-readable status, or "UNAVAILABLE". */
    String status();

    /** Attestation summary already parsed into labels, or "UNAVAILABLE". */
    String attestationSummary();

    void registerCallback(IHeimdallCallback cb);

    void unregisterCallback(IHeimdallCallback cb);
}
