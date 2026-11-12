# SPDX-License-Identifier: Apache-2.0
#
# Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

# Heimdall OS — Research Sweep

**Working name:** Heimdall OS (operator-chosen final name TBD).
**Goal:** a distinct operating system *based on* GrapheneOS (Pixel 9 / `tokay` first), with low-level integrity / anti-bootkit assurance, a privileged Heimdall security service, and a sandboxed on-device AI companion. Not GrapheneOS, and not presented as GrapheneOS.
**Owner / credit:** Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
**License:** Apache-2.0 for this document and for Singular/ty original code. Upstream GrapheneOS / AOSP licenses stay as they are (typically MIT for GrapheneOS standalone work, Apache-2.0 for AOSP, GPLv2 for the Linux kernel).
**Date:** 2026-11-12 (America/New_York).
**Status:** OSINT / literature sweep. Defensive and legal. No malware, no exploit payloads, no live secrets.
**Holds:** `HOLD_VYRNA_UNSYNC`, `lattice_sync: false`. Symbolic lattice anchors are persona markers, not authentication and not firmware secrets.
**Companion document:** `/workspace/heimdall-os/ARCHITECTURE.md` (design brief, same date). This file is the source-backed research behind that brief. It does not replace it.

---

## 0. Method and honesty rule

This sweep used live web search and page fetches of primary documentation (grapheneos.org, source.android.com, kernel.org / Linux docs, Kaspersky Securelist, EFF, Der Spiegel, CalyxOS, iodé, Google security blogs) plus targeted queries against the Wayback Machine for the named handles. Conference talks and vendor research were kept only when a verifiable public URL exists.

**Rule used throughout:** if a handle, claim, or technique could not be confirmed from a credible public source, it is marked **not found / unverified**. Nothing was invented to make the named leads look more useful than they are. "Try harder" here means exhausting the public record and then mapping what is *actually* buildable onto a Pixel 9 — not pretending a Windows rootkit or a pre-kernel AI stub will run on GrapheneOS.

Offensive material that showed up (Equation Group firmware-reprogramming modules, ANT-catalog implants, old offensive GitHub tools) is treated strictly as *threat-model evidence*: what a nation-state can do below the OS, and therefore what an OS can and cannot defend against. This document does not describe how to build, port, or operate any of those implants.

---

## 1. Tight findings

### 1.1 The hard limit (this does not move)

On a Pixel, the **boot ROM is immutable and OEM/Google-signed**, and the early bootloader is similarly vendor-signed and fuse-pinned. There is no third-party hook in that path. **Heimdall, an on-device model, and any "stub" cannot run before the kernel.** Claiming they can is a design error, not a stretch goal.

Anti-bootkit assurance on this hardware comes from:

1. Android Verified Boot (AVB) with a **custom signing key** installed in the device's `avb_custom_key` partition,
2. a **relocked bootloader**,
3. **rollback indexes** stored in tamper-evident hardware,
4. the **Titan M2** hardware root of trust / StrongBox, and
5. **hardware key attestation** that reports the verified-boot state and key fingerprint to a verifier (GrapheneOS Auditor already implements this).

That is the real "before the kernel" story: the hardware refuses to boot a kernel the operator's key did not sign. It is not custom code executing in the boot ROM.

Sources: [Android Verified Boot](https://source.android.com/docs/security/features/verifiedboot/verified-boot), [Boot flow](https://source.android.com/docs/security/features/verifiedboot/boot-flow), [GrapheneOS Build (generating keys)](https://grapheneos.org/build), [Auditor About](https://attestation.app/about).

### 1.2 Named leads — real vs not found

| Lead (as requested) | Verdict | What is actually there | Useful for Heimdall OS? |
|---|---|---|---|
| **Georgia Weidman** | **Verified.** | Founder of Bulb Security; author of *Penetration Testing: A Hands-On Introduction to Hacking* (No Starch, 2014); author of the Smartphone Pentest Framework (SPF), now deprecated in favor of Dagah / Shevirah; DARPA Cyber Fast Track grantee; Black Hat / ShmooCon / DerbyCon speaker. GitHub: [georgiaw/Smartphone-Pentest-Framework](https://github.com/georgiaw/Smartphone-Pentest-Framework). Book: [nostarch.com/pentesting](https://nostarch.com/pentesting). | Methodology only: treat the phone as a *system* (radio, SMS, client-side, physical), not just an app sandbox. SPF itself is an offensive assessment tool and is not something to bake into an OS. |
| **g0tm1lk** (requested spelling) | **Verified as `g0tmi1k`** (Ben Wilson). The "m1l" spelling is the public handle; "g0tm1lk" is a common mistype. | Senior Kali Linux developer / packager ([kali.org/about-us](https://www.kali.org/about-us/)); long-running boot-to-root writeups at [blog.g0tmi1k.com/boot2root](https://blog.g0tmi1k.com/boot2root); VulnHub author (e.g. Stapler); GitHub [g0tmi1k](https://github.com/g0tmi1k/). | Methodology ("enumerate every path, don't stop at the first shell"), not Android boot/firmware techniques. |
| **Kevin Mitnick** | **Verified.** (Died 2023-07-16.) | *The Art of Deception* (2002); decades of public testimony and conference demonstrations on social engineering and physical access. [mitnicksecurity.com/the-art-of-deception](https://www.mitnicksecurity.com/the-art-of-deception). | Threat-model: AVB does not stop an operator being talked into unlocking, handing over a device, or plugging into a malicious USB. GrapheneOS's hardware charging-only USB mode is the relevant existing control. |
| **The Shadow Brokers / Equation Group** | **Verified**, as two related but distinct public records. | **Kaspersky Lab** (Feb 2015) documented the Equation Group's implants, including `nls_933w.dll`, a 2010 module that reprogrammed HDD firmware on many brands and exposed hidden service-area storage — persistence that survives format and OS reinstall. Primary: [securelist.com/equation-the-death-star-of-malware-galaxy/68750](https://securelist.com/equation-the-death-star-of-malware-galaxy/68750/). GrayFish is the later bootkit-style platform that lives largely in the registry and is loaded at boot. **The Shadow Brokers** (2016–2017) separately leaked Equation Group operational tools (the "Lost in Translation" dump, etc.). Those dumps confirm a firmware-and-below threat class; they are not a how-to for this project. | Threat model only. A phone OS **cannot inspect or clean** firmware on a storage controller, a baseband, or a security chip it does not control. The defensive answer is signed firmware, rollback protection, a hardware root of trust, and transparency — not a "scanner" in the AP OS. |
| **Snowden / Guardian / ANT catalog** | **Verified, with a precise attribution.** | The **NSA ANT catalog** (Tailored Access Operations product sheets) was published **29–30 December 2013 by *Der Spiegel***, with Jacob Appelbaum among the co-authors. Primary catalog PDF hosted by the EFF: [eff.org/document/20131230-appelbaum-nsa-ant-catalog](https://www.eff.org/document/20131230-appelbaum-nsa-ant-catalog) and [eff.org/files/2014/01/06/20131230-appelbaum-nsa_ant-catalog.pdf](https://www.eff.org/files/2014/01/06/20131230-appelbaum-nsa_ant_catalog.pdf). Spiegel report: [spiegel.de/...-a-941153.html](https://www.spiegel.de/netzwelt/netzpolitik/neue-dokumente-der-geheime-werkzeugkasten-der-nsa-a-941153.html). The Guardian's core Snowden publications (PRISM, etc.) were earlier in 2013; the ANT catalog is a Snowden-*era* disclosure, not a Guardian exclusive. Relevant entries for a firmware threat model: **DEITYBOUNCE** (Dell PowerEdge BIOS / SMM persistence), **IRATEMONK** (HDD-firmware implant, MBR substitution, multi-vendor), **COTTONMOUTH** / **HOWLERMONKEY** (USB hardware implant + RF transceiver). | Same lesson as Equation: implants below the OS survive OS reinstall. On a Pixel, the comparable surfaces are **baseband firmware, Titan M2 firmware, bootloader, and storage firmware** — all vendor-signed, not operator-writable, and not a place Heimdall can "sit." |
| **Qihoo 360 / UnicornTeam (Unicorn Team)** | **Verified.** | Radio / baseband / SDR research group at 360 Technology, founded by Qing Yang. Public work includes GSM / LTE security, fake-base-station and RRC-redirection / LTE-downgrade research, femtocell work, GPS spoofing (DEF CON 23, 2015), and the book *Inside Radio: An Attack and Defense Guide*. Speakers: Lin Huang, Haoqi Shan, Weiguang Li, Yuwei Zheng, Wanqiao Zhang, and others, at Black Hat, DEF CON, HITB, CanSecWest. Example: [HITB 2019 bio, Weiguang Li](https://archive.conference.hitb.org/hitbsecconf2019ams/speakers/weiguang-li/); DEF CON 23 GPS talk coverage ([eWeek](https://www.eweek.com/security/chinese-unicorn-team-hacks-gps-at-defcon/), [Forbes](https://www.forbes.com/sites/thomasbrewster/2015/08/08/qihoo-hacks-drone-gps/)). | Directly useful for the **baseband / radio threat model**. Confirms the cellular modem is a separate computer the AP OS does not audit. Defensive OS responses are isolation (IOMMU), treating shared memory as untrusted, disabling 2G / offering LTE-only, and never trusting the cellular network for time or identity. GrapheneOS already takes this stance. |
| **D4rkcat** | **Public GitHub trace, limited credibility as a research source.** | GitHub user [d4rkcat](https://github.com/d4rkcat) (joined 2013): mid-2010s offensive scripts (WPA handshake tools, ARP-spoof wrappers, a "ZIB-Trojan" repo, etc.). No peer-reviewed work, no conference talks, and **no archived blog of OS/firmware writeups** was found on the live web or via Wayback queries. | **Not used.** The public repos are offensive tooling of uneven quality and are irrelevant to a defensive GrapheneOS fork. They are not cited further. |
| **R4v3n** | **Not found as a single definitive public authority.** | The handle is used by multiple CTF players (CTFtime profiles, assorted GitHub accounts, a site at r4v3n.org). No one public "R4v3n" with a body of kernel, firmware, or Android writeups could be uniquely identified. | **Not used.** Unverified as the intended researcher. |
| **Am0nsec** (`am0nsec`) | **Verified.** | Paul L., security consultant since 2018; blog [amonsec.net](https://amonsec.net/about/); GitHub [am0nsec](https://github.com/am0nsec). Public work is **Windows internals, AMSI, Object Manager, VX / malware-dev notes, exploit development** — not Android. | Negative lesson, and an important one: the classic Windows "hook the syscall table / patch a module" monitor **is a rootkit-shaped design**. Translating it onto Android (hooking Binder or syscalls from a kernel module) would *be* a bootkit/rootkit and would fight GrapheneOS's signed-module + lockdown policy. The honest equivalent is SELinux / LSM / a privileged userspace service. |
| **Ch3rn0byl** | **Verified.** | Jon; blog [offensive.dev](https://offensive.dev/) (author page [offensive.dev/author/ch3rn0byl](https://offensive.dev/author/ch3rn0byl/)); GitHub [ch3rn0byl](https://github.com/ch3rn0byl). Public work is **Windows kernel vulnerability research** (e.g. root-cause of CVE-2023-28218 in `afd.sys`). | Same negative lesson as am0nsec: deep kernel-hooking skill is real, and it is the *wrong* shape for a locked, verified-boot Android kernel. Use it as a reminder of what attackers do, not as a template for Heimdall. |
| **GH0STAnon** / Gh0stAn0n | **Thin public trace; do not conflate with Gh0st RAT.** | A GitHub / Intigriti bug-bounty profile under Gh0stAn0n exists, with little published technical writing. Separately, **Gh0st RAT** is a well-known mid-2000s Chinese remote-access family (C.Rufus Security Team) and is a *different* thing. No substantive public OS or firmware writeups clearly attributable to "GH0STAnon" were found. | **Not used.** Unverified as a research source. |
| **dark-hat-sec** | **Not found / unverified.** | No credible forum, blog, IRC network, or paper trail matching this name as a security community turned up on the live web or in Wayback-oriented queries. Nearby names (Darknet.org.uk, DarkScience, dark-sec.net) are different projects. | **Not used.** |
| **xetron** / Xetron | **The company is real; a public individual researcher is not clearly the intended lead.** | **Xetron** is a Northrop Grumman cybersecurity business unit (Cincinnati area) working on government / intelligence cyber programs ([Wikipedia: Xetron](https://en.wikipedia.org/wiki/Xetron)). The name also appears as a CTF team and as a forum handle. Public, citable engineering writeups from that organization that could be built into a civilian Android OS were **not found**. | **Not used as a technique source.** Existence of a well-resourced government cyber shop is threat-model context only (same class as Equation / ANT). |
| **z00n** | **Verified as a public handle, limited relevance.** | VulnHub author page [vulnhub.com/author/z00n,357](https://www.vulnhub.com/author/z00n,357/) with walkthroughs (Quaoar, Sedna, Pluck, etc.). A CXSECURITY credit for a 2017 embedded-httpd DoS also exists. A nearby but not proven-identical blog is [z00nx.github.io](https://z00nx.github.io/). | Boot-to-root writeups, not Android OS internals. Methodology only. |

**Bottom line on the named sweep:** the people and leaks that are real (Weidman, g0tmi1k, Mitnick, Equation / Shadow Brokers, ANT catalog, UnicornTeam, am0nsec, ch3rn0byl) reinforce a conclusion the hardware already forces: **the interesting attacks live in firmware, radio, and people, and the workable defenses are verified boot, a hardware root of trust, isolation, and signed updates — not a pre-kernel implant and not a syscall hook.** Several requested handles simply do not have a credible public body of work. That is the honest result of looking.

---

## 2. Buildable techniques, by layer

For each item: what it is, **what it buys you** (one or two lines), and a primary source. "Already in GrapheneOS" means a fork should **keep and not regress** it, and should only extend it carefully.

### (1) Verified Boot / AVB, dm-verity, rollback, custom keys, relock

**AVB 2.0 and the boot flow.** The bootloader verifies a signed `vbmeta` image, which carries hashes / hashtrees for `boot`, `dtbo`, `system`, `vendor`, and other partitions, chained to a root of trust. Small partitions are hashed whole; large ones use a **dm-verity** hashtree verified continuously as blocks are read. A mismatch at boot means the device does not boot; a mismatch at runtime (in `restart` mode) reboots into `eio` and surfaces a RED corruption screen.

- **What it buys you:** a locked Pixel will not execute a kernel or a system image the operator's key did not sign, and runtime corruption of system partitions is detected. This is the actual anti-bootkit control.
- **Sources:** [Verified Boot](https://source.android.com/docs/security/features/verifiedboot/verified-boot), [Boot flow (GREEN / YELLOW / ORANGE / RED)](https://source.android.com/docs/security/features/verifiedboot/boot-flow), [AVB 2.0 README](https://android.googlesource.com/platform/external/avb/+/main/README.md).

**Rollback protection.** Each partition carries a rollback index. The bootloader compares it to a value in tamper-evident storage (on Pixels, backed by the security chip / fuses) and refuses a lower index. The stored value is updated only after a successful boot (on A/B devices, after the slot is marked `SUCCESSFUL`).

- **What it buys you:** a transient kernel exploit cannot persist by flashing an older, vulnerable-but-still-signed build.
- **Sources:** [Verified Boot — Rollback protection](https://source.android.com/docs/security/features/verifiedboot/verified-boot), [AVB README](https://android.googlesource.com/platform/external/avb/+/main/README.md).

**Custom AVB signing keys and a relocked bootloader.** GrapheneOS's official process: generate a per-device-variant RSA-4096 AVB key, extract `avb_pkmd.bin`, flash it to `avb_custom_key`, sign the build with release keys (not the public test keys), then `fastboot flashing lock`. A locked device with a *custom* root of trust boots in **YELLOW** (warning screen, OS fingerprint shown) rather than GREEN (Google's stock key). That is expected and correct. Unlocking or leaving the bootloader unlocked is ORANGE and **throws the anti-bootkit story away**. Returning to stock requires `fastboot erase avb_custom_key` before locking.

- **What it buys you:** the phone will only boot *your* signed images, and hardware attestation will report *your* verified-boot key fingerprint. This is mandatory for a named fork.
- **Sources:** [GrapheneOS Build — Generating release signing keys](https://grapheneos.org/build), [GrapheneOS CLI install](https://grapheneos.org/install/cli) (includes `fastboot erase avb_custom_key` and Auditor notes). GrapheneOS generates distinct keys per device variant (`make_key` for `releasekey`, `platform`, `shared`, `media`, `networkstack`, `bluetooth`, `sdk_sandbox`, `gmscompat_lib`, `nfc`, plus `avb.pem`).

**Yellow-state is not a downgrade.** Users (and Auditor) must be taught that YELLOW + a known custom key + LOCKED is the intended state of a fork. ORANGE (unlocked) is the failure state.

**GrapheneOS already extends verified boot to out-of-band system APK updates** via signed **fs-verity** metadata, checked at install and at boot, with downgrade and cross-device package substitution blocked, and the persistent package-parsing cache disabled so it cannot bypass the checks.

- **What it buys you:** "I updated Settings / Vanadium / Auditor out of band" does not punch a hole in verified boot. A fork must keep this; dropping it would be a regression.
- **Source:** [GrapheneOS Features — Enhanced verified boot](https://grapheneos.org/features).

**Trademark / naming.** A published derivative **must replace GrapheneOS branding**. Only an unmodified official-source build with a different update URL may be called an "unofficial build." Anything more is a distinct OS based on GrapheneOS.

- **Source:** [GrapheneOS FAQ — name and logo](https://grapheneos.org/faq).

### (2) Hardware root of trust, Titan M2, Key Attestation, Auditor, TEE / StrongBox

**Titan M2 and StrongBox.** Pixel 6 and newer (including Pixel 9) ship a discrete Titan M2 security chip used as the Android **StrongBox** Keymaster: keys can be generated and stored in the HSM rather than only in the TEE on the application processor. Titan M2 also participates in verified boot and rollback. The Tensor security core is a separate on-SoC secure element that hardens boot and runtime key protection. Titan M2 **firmware is not open source** (Google discussed source in 2018 for the earlier Titan M; it was not released). Heimdall cannot be installed *into* Titan.

- **What it buys you:** attestation keys and high-value secrets live in a chip with a much smaller attack surface than the main CPU. An AP-kernel compromise does not automatically yield those keys.
- **Sources:** [Google Security Blog — Pixel 6](https://security.googleblog.com/2021/10/pixel-6-setting-new-standard-for-mobile.html), [Auditor About (StrongBox / Titan M)](https://attestation.app/about), [Android Key Attestation](https://developer.android.com/privacy-and-security/security-key-attestation). Academic context (defensive awareness, not a recipe): *Reversing and Fuzzing the Google Titan M Chip*, ACM, [doi 10.1145/3503921.3503922](https://dl.acm.org/doi/fullHtml/10.1145/3503921.3503922).

**Hardware Key Attestation.** A hardware-backed key's certificate chain, rooted at a Google attestation root (and checked against the revocation list), carries the **verified-boot state**, **verified-boot key**, a **hash of verified-boot-protected data**, OS / patch versions, and the security level (`TrustedEnvironment` vs `StrongBox`). Validation of the chain **must be done off-device**: a compromised phone can lie to itself.

- **What it buys you:** a remote or second-device verifier can cryptographically confirm "this is a locked Pixel 9, booting this exact OS key and this OS version," not just "an app on the phone says so."
- **Sources:** [Android Key Attestation](https://developer.android.com/privacy-and-security/security-key-attestation), [AOSP attestation schema](https://source.android.com/docs/security/features/keystore/attestation).

**GrapheneOS Auditor protocol.** Auditor implements a **Trust-On-First-Use pairing**: the Auditee generates a persistent hardware-backed key (and, on supported Pixels including Pixel 9, an attest-key and StrongBox). The first check is bootstrapped from the Google attestation root; later checks pin the pairing key and detect OS downgrades, bootloader unlocks, verified-boot key changes, and (with software checks chained from the hardware result) a wider device-state set. Local (second phone) and remote ([attestation.app](https://attestation.app/about), with email alerts) verifiers are both supported. Alternative OS keys can be allowlisted; a Heimdall fork **must** ship its verified-boot key fingerprint into a verifier (its own, or a fork of Auditor) or the protocol will not recognize the device as legitimate.

- **What it buys you:** continuous, hardware-rooted "is this still the phone I paired, still locked, still on a current signed build?" — the right userspace extension of measured boot. This is the correct place to hang Heimdall's integrity signal, not the boot ROM.
- **Sources:** [attestation.app/about](https://attestation.app/about), [Attestation compatibility guide](https://grapheneos.org/articles/attestation-compatibility-guide), [Auditor protocol source](https://github.com/GrapheneOS/Auditor/blob/main/app/src/main/java/app/attestation/auditor/AttestationProtocol.java). Pixel 9 (`tokay`) is on the supported and StrongBox / attest-key lists.

**Trusty TEE.** Android's Trusty is a TEE OS for isolated trusted apps, reached through a narrow IPC. On Pixels, Trusty / the Tensor security core is Google-controlled. Adding a custom Trusty TA is not a realistic Phase-1 or even Phase-2 move (you do not control that firmware signing). Use StrongBox + Auditor instead.

- **Source:** [Trusty TEE](https://source.android.com/docs/security/features/trusty).

**Limit of attestation (be blunt).** Attestation measures **boot-time** integrity and a set of hardware properties. It does **not** detect a kernel exploit that happens after a successful verified boot. Any Heimdall "green" state that claims otherwise is lying. Runtime detection is a different, weaker, and necessary layer (see §3 and §5).

### (3) Kernel self-protection: KASLR, CFI, SELinux, LSM, IMA/EVM, eBPF, dm-verity

**Keep what GrapheneOS already ships** (Pixel 8–10 / Pixel 9 is a first-class target):

- Clang **type-based CFI** in the kernel, plus **BTI** on ARMv9 for functions CFI does not cover.
- Higher-entropy **KASLR** (4-level page tables).
- **Hardware memory tagging (MTE)** on slab / page_alloc / non-executable vmalloc (Pixel 8+ hardware; Pixel 9 has it).
- **hardened_malloc** in userspace, with MTE, quarantine, zero-on-free, out-of-line metadata.
- **Forced kernel module signing** with **per-build RSA-4096 / SHA-256 keys**, and **lockdown in confidentiality mode**, so even a broken SELinux policy or a deep userspace compromise cannot load an unsigned module or casually read kernel memory.
- Hardened **SELinux** and **seccomp-bpf** for the app sandbox; dynamic code loading blocked for nearly the entire base OS.
- Standard AOSP mitigations underneath (ASLR, SSP, Shadow Call Stack, etc.).

**What it buys you:** a much smaller chance that a memory-corruption 0-day becomes a reliable kernel-code-execution primitive, and a hard barrier against "drop a kernel module and hook syscalls" — which is exactly the Windows-Heimdall-stub shape, and which this kernel is built to refuse.

**Sources:** [GrapheneOS Features](https://grapheneos.org/features), [hardened_malloc](https://github.com/GrapheneOS/hardened_malloc), [Kernel Self-Protection](https://www.kernel.org/doc/html/latest/security/self-protection.html), [Kernel module signing](https://docs.kernel.org/admin-guide/module-signing.html), [kernel_lockdown(7)](https://man7.org/linux/man-pages/man7/kernel_lockdown.7.html).

**Linux LSM, IMA/EVM — honest status on Android.** Integrity Measurement Architecture (IMA) and Extended Verification Module (EVM) can measure and (with EVM) HMAC-protect file metadata; Linux also has an IMA hook for device-mapper configuration. The Android common kernel **contains** this code, and a 2015 Linux Security Summit talk explored enabling it on Android ([LSS 2015, "IMA/EVM on Android Device"](https://kernsec.org/files/lss2015/LSS2015_IMA_EVM_On_Android.pdf)). **Production Pixel / GrapheneOS kernels do not ship with IMA/EVM enabled as a user-facing verified-boot substitute.** AVB + dm-verity + fs-verity already cover the system image. Turning IMA on is a research direction (measured userspace beyond AVB), with real costs: policy, performance, key management, and the risk of breaking the update path. It is **not** a Phase-1 item and is not "better AVB."

- **Sources:** [kernel IMA Kconfig (Android common)](https://android.googlesource.com/kernel/common/+/d30b996835c08018a70dd52c588ba15de1c8378b/security/integrity/ima/Kconfig), [LSS 2015 slides](https://kernsec.org/files/lss2015/LSS2015_IMA_EVM_On_Android.pdf).

**eBPF monitoring.** The Android common kernel supports eBPF and BPF-LSM. In production Android, **program load is restricted to a privileged `bpfloader` domain**; ordinary apps cannot load BPF. A Heimdall monitor implemented as a **system-signed BPF program**, loaded by the platform bpfloader, audited, and confined by SELinux, is a legitimate direction for *runtime* anomaly signals (unexpected exec, unexpected mount, unexpected Binder callers). It is not a replacement for AVB, and it is not an excuse to hook syscalls from an out-of-tree module (lockdown will refuse that).

- **What it buys you:** optional, privilege-bounded runtime telemetry for heimdalld, with a documented kernel API, instead of a rootkit.
- **Sources:** [BPF LSM docs](https://github.com/droidian-devices/android_kernel_common/blob/android-mainline/Documentation/bpf/prog_lsm.rst) (same text lives in upstream kernel docs), LPC 2023 "Modernizing Android BPF", Android `bpfloader` SELinux policy in AOSP sepolicy.

**dm-verity** is already listed in §1; it is the runtime half of verified system partitions. Do not weaken `restart`/`eio` handling.

### (4) Baseband / firmware threat model — what the OS can and cannot do

**What the public research actually showed.**

- **Equation `nls_933w.dll` / IRATEMONK / GrayFish:** firmware on a storage device can be a persistence layer the OS never sees. Format and reinstall do not clear it. ([Kaspersky Securelist](https://securelist.com/equation-the-death-star-of-malware-galaxy/68750/), [ANT catalog / IRATEMONK](https://www.eff.org/files/2014/01/06/20131230-appelbaum-nsa_ant_catalog.pdf).)
- **DEITYBOUNCE:** BIOS / SMM persistence on servers, implanted by reflash or interdiction. Same class, different component. (ANT catalog, same PDF.)
- **UnicornTeam:** LTE RRC redirection can force a handset onto a malicious GSM network; fake base stations and IMSI catchers are practical; GPS can be spoofed with modest SDR hardware; cellular modem firmware is rarely updated and is a separate attack surface. The AP OS is a spectator to much of this. (HITB / DEF CON / OAI workshop talks cited in §1.)

**What a phone OS *can* defend.**

- **IOMMU isolation of the baseband (and Wi-Fi, BT, GPU, UFS, etc.)**, with drivers treating shared memory as untrusted. GrapheneOS's position: a baseband compromise must *also* exploit the OS; isolation is both hardware and software. ([GrapheneOS FAQ](https://grapheneos.org/faq), [discussion: baseband isolation](https://discuss.grapheneos.org/d/2286-is-baseband-isolation-a-software-thing-or-a-hardware-thing).)
- **LTE-only mode**, disabling 2G / 3G / 5G to cut legacy and bleeding-edge cellular attack surface. ([GrapheneOS Features](https://grapheneos.org/features).) This reduces risk; it does not make the network trustworthy.
- **Never trust the cellular network** for time, identity, or "am I being tracked" heuristics. Airplane mode is the only way to avoid cellular tracking. Authenticated end-to-end encryption is how you avoid trusting the carrier. GrapheneOS is explicit that "IMSI-catcher detector" gimmicks are a false sense of security. ([GrapheneOS FAQ — cellular tracking](https://grapheneos.org/faq).)
- **Signed, rollback-protected vendor firmware** as Google ships it, applied through the official update path. A fork must **keep current Pixel firmware** and not freeze it. You will not "audit and replace" Titan, bootloader, or baseband firmware.
- **Hardware USB-C port control** (GrapheneOS: charging-only when locked, data lines disabled at the controller). This is the practical Mitnick / evil-maid / COTTONMOUTH-class USB defense that a Pixel can actually implement. ([GrapheneOS Features](https://grapheneos.org/features).)

**What a phone OS *cannot* defend.**

- It cannot run code in the baseband, in Titan M2, in the boot ROM, or in storage-controller firmware.
- It cannot "scan" those firmwares for implants in any trustworthy way from the AP.
- It cannot stop a supply-chain or interdiction attack that replaces a phone before the operator first boots it (TOFU / Auditor pairing *detects later changes*, not a phone that was already evil at first boot — Auditor itself documents the first-check caveats, including leaked attestation keys and proxying).
- It cannot make 2G/4G/5G protocols honest.

**What it buys you to be this blunt:** Heimdall's job on radio/firmware is to *expose and preserve* GrapheneOS's existing controls (LTE-only, USB policy, IOMMU, firmware updates, Auditor), and to never show a "baseband clean" badge it cannot justify.

### (5) Realistic Heimdall design: `heimdalld` + attestation + sandboxed companion

This is the honest translation of "bake Heimdall into the OS, stubs, ghostlight.core, before the kernel."

**`heimdalld` — a privileged Binder/AIDL system service, not a kernel hook.**

- Native service, started by `init`, registered with `servicemanager`, interface defined in AIDL, SELinux type and `service_contexts` of its own, permission checks on every transaction (SELinux *and* Android permissions). Platform-signed. Not a user-installed app pretending to be the OS.
- Official pattern: [AIDL overview](https://source.android.com/docs/core/architecture/aidl), [AIDL backends](https://source.android.com/docs/core/architecture/aidl/aidl-backends), [Binder IPC](https://source.android.com/docs/core/architecture/hidl/binder-ipc), [AIDL Binder codelab](https://android.googlesource.com/platform/system/tools/aidl/+/refs/heads/main/codelab/README.md), [Meta Red Team X on "system app" meanings](https://rtx.meta.security/reference/2024/07/03/Android-system-apps.html).
- **What "stubs" should mean:** stable AIDL interfaces (`IHeimdallAttestation`, `IHeimdallIntegrity`, `IHeimdallPolicy`) that other OS components and a companion app call. Not syscall hooks, not inline hooks, not "implant before `init`."
- **What it does:**
  1. Read verified-boot state (`androidboot.verifiedbootstate`, vbmeta digest) and expose it.
  2. Act as a first-party **Auditor client**: trigger / cache hardware attestation, talk to a verifier (local or the operator's server), alert on unlock, key change, rollback, or failed attestation.
  3. Optionally ingest **privilege-bounded** runtime signals (crash reports already produced by hardened_malloc / MTE, selected auditd/SELinux denials, optional bpfloader-loaded BPF programs). Anomaly detection, not "we caught a nation-state firmware implant."
  4. Enforce operator policy already expressible in the OS (USB mode, network, leftover lock, auto-reboot) rather than inventing a parallel MAC.
- **What it does not do:** load unsigned kernel modules, hook syscalls, claim pre-kernel execution, or declare the baseband "clean."

**On-device AI companion (ghostlight.core, sandboxed).**

- A normal (or `priv-app`) Android app, **isolated by the standard app sandbox**, no `android:sharedUserId` with the system, **no network by default** (or a toggle that is off), talking to `heimdalld` only through a narrow, permission-gated AIDL.
- Model weights on-device, operator-only, offline-first. It can summarize integrity reports, walk the operator through Auditor pairing, and search a local vault. It is **not** in the TCB for verified boot: compromising the companion must not compromise `heimdalld` or attestation keys.
- Dynamic code loading should stay blocked; any inference runtime has to live inside that policy (this is a real engineering constraint, not a slogan).
- **What it buys you:** companionship and operator UX without enlarging the boot chain or the kernel TCB. If the model is malicious or exploited, SELinux still holds the rest of the OS.

**Look and feel (BlackFrame / Black Aurora)** is a launcher, theme, boot animation, and SystemUI overlay — Phase 1, no reflash required. It does not provide security by itself.

### (6) Prior art: security-focused AOSP / Lineage forks

| Project | What they actually changed | Lesson for a Heimdall fork | Sources |
|---|---|---|---|
| **GrapheneOS** | Hardened AOSP on Pixels only. Full verified boot with custom keys and relock; Auditor; hardened_malloc; kernel CFI / MTE / signed modules / lockdown; fs-verity for system APK updates; USB-C hardware control; LTE-only; no microG bundled; monthly firmware+kernel+OS updates. | **The base to keep.** A fork that drops update cadence, unlocks the bootloader, or adds a privileged Google-services reimplementation is weaker than upstream. | [grapheneos.org/features](https://grapheneos.org/features), [grapheneos.org/faq](https://grapheneos.org/faq), [grapheneos.org/build](https://grapheneos.org/build) |
| **CalyxOS** | Privacy-oriented, Pixel and some others. Full verified boot and relock. Bundles **microG**. 2026 signing redesign: **offline HSM (YubiHSM 2)**, private keys never in plaintext, **Shamir 3-of-5** wrap-key custody, append-only audit trail of signing operations, PKCS#11 Android signing, **Trail of Bits** audit of the ceremony. | **Adopt the signing ceremony**, not the microG default. For a defense-oriented fork, how keys are generated, stored, and used is as important as kernel flags. Calyx published the first well-documented complete PKCS#11 Android signing path. | [Security FAQ](https://calyxos.org/docs/guide/security/security-faq/), [HSM signing redesign, 2026-02-10](https://calyxos.org/news/2026/02/10/calyxos-hsm-signing/), [Features](https://calyxos.org/features/list/) |
| **DivestOS** | Soft fork of **LineageOS** (not AOSP-from-scratch). Automated **kernel CVE patching**, `hardenDefconfig()`, optional GrapheneOS-inspired flags (`-ftrivial-auto-var-init=zero`), Mull browser, relock / verified-boot hashes on a subset of devices. **Project ended December 2024** (final update 2024-12-18); no longer a living upstream. | The kernel-CVE automation idea is worth studying historically. Do not depend on DivestOS as a living tree. For Pixels, GrapheneOS already carries current kernels. | [divestos.org technical details](https://divestos.org/pages/technical_details), [end-of-project post](https://divested.dev/pages/blog-2024-12-23-ending_divestos) |
| **iodéOS** | LineageOS-based, de-Googled, **microG**, Trust interface, built-in DNS / connection blocker (they describe it as a local MITM of app connections against blocklists), privacy app bundle. Monthly OTAs. Privacy-first, **not** GrapheneOS-class hardening. Independent reviews consistently rank it below GrapheneOS (and usually below CalyxOS) on verified-boot / exploit-mitigation depth. | Take UX ideas (clear network-destination UI) if wanted. Do not take the blocker architecture as a security boundary, and do not treat iodé as a hardening upstream. | [iode.tech/iodeos](https://iode.tech/iodeos/), [iodé blocker docs](https://iode.tech/documentation/iode-adblocker-the-iode-blocker/) |

Independent comparisons that match this ranking (GrapheneOS ≫ CalyxOS ≈ other privacy ROMs on hardening): [eylenburg Android OS comparison](https://eylenburg.github.io/android_comparison.htm), Kuketz / THREE CATS reviews.

---

## 3. Legitimate directions that push the envelope

These are real, published, and legal. They are how you go *past* "just stock GrapheneOS" without lying about the boot ROM.

1. **Userspace measured boot, chained from hardware attestation.** This is Auditor's design: hardware result → pairing key → software checks (OS config, app versions, patch level). Heimdall should *extend* that chain (heimdalld version, policy digest, companion APK fs-verity) and never pretend the extension is as strong as the hardware prefix. [attestation.app/about](https://attestation.app/about).

2. **Firmware / binary transparency for the fork's own images.** Google already publishes a **Pixel Binary Transparency Log** (build fingerprint + VBMeta digest) for Pixel 6+ factory images, so a signed-but-unpublished malicious image can be detected by anyone watching the log. [Pixel Binary Transparency](https://developers.google.com/android/binary_transparency/pixel_overview), [Google Security Blog, 2023-08](https://security.googleblog.com/2023/08/pixel-binary-transparency-verifiable.html). A Heimdall fork should publish an **append-only log of every signed `vbmeta` digest and build fingerprint**, independently monitored. This does not open Pixel *vendor* firmware, but it raises the bar for the fork's own signing key being abused.

3. **Reproducible builds.** GrapheneOS / AOSP document reproducing a past build by pinning `BUILD_DATETIME` and `BUILD_NUMBER`; compare **unsigned** artifacts (release signatures cannot be reproduced without the private keys). [GrapheneOS Build — Reproducible builds](https://grapheneos.org/build). A fork should make official builds reproducible by third parties, then point Auditor / the transparency log at those artifacts.

4. **HSM + multiparty custody for signing keys (CalyxOS 2026 model).** Offline HSM, no plaintext private keys, Shamir shares, append-only signed audit of every signing operation, external audit of the ceremony. [CalyxOS HSM post](https://calyxos.org/news/2026/02/10/calyxos-hsm-signing/). This is the highest-leverage "out of the box" improvement a small project can make: it addresses the Equation / ANT lesson that *whoever can sign, owns every device*.

5. **Keep GrapheneOS's fs-verity completion for system APKs, and apply it to Heimdall components.** Every first-party APK Heimdall ships should be under the same signed fs-verity regime. [GrapheneOS Features](https://grapheneos.org/features).

6. **IMA/EVM as a research track only**, after AVB + Auditor + transparency are solid, and only if a policy can be written that does not break OTAs. [LSS 2015](https://kernsec.org/files/lss2015/LSS2015_IMA_EVM_On_Android.pdf).

7. **Privilege-bounded eBPF LSM programs** for runtime signals, loaded only by the platform bpfloader, reviewed like kernel code. Not a third-party "EDR rootkit."

8. **Monthly update pipeline as a security feature.** A fork that cannot ship Pixel firmware and GrapheneOS/AOSP security patches on cadence is less safe than official GrapheneOS, regardless of theming or a companion AI. Budget for this before budgeting for kernel experiments.

---

## 4. The ten most useful, buildable techniques (short list)

| # | Technique | What it buys you | Source |
|---|---|---|---|
| 1 | **Custom AVB key + signed `user` builds + relocked bootloader** (YELLOW, not ORANGE) | The Pixel will not boot a kernel you did not sign. This is anti-bootkit. | [source.android.com verified-boot](https://source.android.com/docs/security/features/verifiedboot/verified-boot), [grapheneos.org/build](https://grapheneos.org/build) |
| 2 | **Rollback indexes in Titan-backed storage** | Blocks persist-via-downgrade after a one-shot exploit. | [Verified Boot — rollback](https://source.android.com/docs/security/features/verifiedboot/verified-boot) |
| 3 | **dm-verity + GrapheneOS fs-verity for system APK updates** | Continuous verification of system partitions *and* out-of-band OS APKs. | [Verified Boot](https://source.android.com/docs/security/features/verifiedboot/verified-boot), [GrapheneOS Features](https://grapheneos.org/features) |
| 4 | **StrongBox / Titan M2 hardware key attestation** | Off-device proof of locked state, OS key, and OS version. Keys not extractable from the AP. | [attestation.app/about](https://attestation.app/about), [Key Attestation](https://developer.android.com/privacy-and-security/security-key-attestation), [Pixel 6 security blog](https://security.googleblog.com/2021/10/pixel-6-setting-new-standard-for-mobile.html) |
| 5 | **Auditor protocol, extended with the fork's AVB fingerprint** | TOFU pairing and scheduled remote alerts — userspace measured boot. | [attestation.app/about](https://attestation.app/about), [compatibility guide](https://grapheneos.org/articles/attestation-compatibility-guide) |
| 6 | **Keep GrapheneOS kernel posture** (CFI, BTI, MTE, KASLR, signed modules, lockdown confidentiality, hardened_malloc, SELinux/seccomp) | Refuses the "load a module and hook syscalls" design; raises 0-day cost. | [GrapheneOS Features](https://grapheneos.org/features), [module signing](https://docs.kernel.org/admin-guide/module-signing.html), [lockdown(7)](https://man7.org/linux/man-pages/man7/kernel_lockdown.7.html) |
| 7 | **`heimdalld` as a platform AIDL service** + optional bpfloader BPF | Privileged integrity service with a stable "stub" API, without becoming a rootkit. | [AIDL overview](https://source.android.com/docs/core/architecture/aidl), [Binder codelab](https://android.googlesource.com/platform/system/tools/aidl/+/refs/heads/main/codelab/README.md) |
| 8 | **Calyx-style HSM + Shamir signing ceremony and an append-only transparency log** | Compromising a laptop does not silently give an attacker a valid OS for every phone; published digests make a rogue signed build visible. | [CalyxOS HSM 2026](https://calyxos.org/news/2026/02/10/calyxos-hsm-signing/), [Pixel Binary Transparency](https://developers.google.com/android/binary_transparency/pixel_overview) |
| 9 | **Reproducible official builds** | Independent parties can confirm the binary matches the published source, except for the signature itself. | [GrapheneOS Build](https://grapheneos.org/build) |
| 10 | **Preserve baseband isolation, LTE-only, hostile-network stance, hardware USB-C control, and current vendor firmware OTAs** | The defenses that actually correspond to UnicornTeam / ANT / Equation lessons, without fake "firmware clean" claims. | [GrapheneOS Features](https://grapheneos.org/features), [GrapheneOS FAQ](https://grapheneos.org/faq), [UnicornTeam / HITB](https://archive.conference.hitb.org/hitbsecconf2019ams/speakers/weiguang-li/), [ANT catalog](https://www.eff.org/document/20131230-appelbaum-nsa-ant-catalog), [Kaspersky Equation](https://securelist.com/equation-the-death-star-of-malware-galaxy/68750/) |

---

## 5. Recommended next build step

Do **not** start a full GrapheneOS source sync and custom ROM as the first move. A fork that is late on firmware patches is a security downgrade. Follow the Phase 1 already set in `ARCHITECTURE.md`, made concrete by this sweep:

**Immediate (no reflash, Pixel 9 already on official GrapheneOS):**

1. **BlackFrame / Black Aurora launcher and SystemUI theme** (look and feel only).
2. **Heimdall companion app** as a normal, network-off-by-default, sandboxed app: Auditor-compatible integrity UI, local policy status (USB, network, lock), and a stub AIDL client interface designed so it can later bind to a real `heimdalld`.
3. **Pair the Pixel 9 with Auditor** (second device or attestation.app) *now*, so the operator already has a hardware-backed baseline before any fork exists.

**In parallel, on paper and in a key-ceremony design doc (no keys in git, no keys in chat):**

4. Name the OS (not "GrapheneOS").
5. Draft a **Calyx-inspired signing ceremony** (HSM, Shamir custody, append-only log) and a **transparency-log** format (`vbmeta` digest + build fingerprint).
6. Write the **AIDL for `heimdalld`** and the SELinux types, as a patch series that can land in a later user-build — but do not ship a signed ROM until the update pipeline and key custody are real.

**Only then** (Phase 2): official GrapheneOS source, per-device-variant keys generated per [grapheneos.org/build](https://grapheneos.org/build), `user` builds, `avb_custom_key`, relock, Auditor allowlist of the new fingerprint, monthly follow of upstream.

That is the out-of-the-box path that survives contact with the hardware: **measured and attested from Titan M2 upward, companion in a sandbox, stubs as AIDL, signing treated like a weapon, no fairy tale about code before the kernel.**

---

## 6. What this sweep deliberately did not do

- No exploit PoCs, no implant reconstruction, no "how to reflash HDD or baseband firmware," no reproduction of Shadow Brokers tool usage.
- No live secrets, signing keys, or device identifiers.
- No claim that Motorola is a GrapheneOS target today (partnership announced MWC 2026; official support aimed at some 2027 flagships — see `ARCHITECTURE.md` §2).
- No use of unverified handles as authority.

*End of research sweep, 2026-11-12, America/New_York.*
