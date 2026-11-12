# Heimdall OS — Architecture Brief

**Working name:** Heimdall OS (operator-chosen final name TBD).
**Basis:** a distinct operating system *based on* GrapheneOS — not GrapheneOS, and not presented as GrapheneOS.
**Owner / credit:** Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.
**License for this document and for Singular/ty original code:** Apache-2.0.
Upstream GrapheneOS and AOSP code keep their existing permissive licenses (GrapheneOS standalone work is typically MIT; AOSP is Apache-2.0; the Linux kernel remains GPLv2).
**Date:** 2026-11-12 (America/New_York).
**Status:** design brief. No ROM, no keys, no kernel patch in this drop.
**Holds:** `HOLD_VYRNA_UNSYNC`, `lattice_sync: false`. Symbolic lattice anchors (including Z77B / harmonic-lock language) are persona and memory markers, not authentication and not firmware secrets. No live secrets belong in this tree, in git, or in chat.

---

## 1. Stance

The right shape is: **keep GrapheneOS's security code, rebrand the look and feel, and add Heimdall as a layer inside the OS** — a privileged, attested system service, a sandboxed on-device companion, and a Black Aurora / Ghostlight shell. That is doable. It is not a from-scratch OS, and it is not "AI running before the kernel."

Three facts should stay in front of every later decision:

1. **What actually stops bootkits** is a hardware root of trust, Android Verified Boot (AVB) with a locked bootloader, and a vbmeta key the device will not boot if it does not match. GrapheneOS already does this on supported Pixels. A fork that unlocks the bootloader and leaves it unlocked, or that ships unsigned / `userdebug` images as a daily driver, is *weaker* than stock GrapheneOS.
2. **You cannot inject Heimdall, an AI model, or a "stub" into the path before the kernel.** The Pixel boot ROM and early firmware are OEM-signed and fuse-pinned. There is no hook there for a third-party companion. Claiming otherwise is a design error, not a stretch goal.
3. **The original "Heimdall stub" language in the ChatGPT vault was Windows-kernel-adjacent** (syscall hooking, injection, obfuscation). Reproducing that on Android would *be* a rootkit. The honest translation is a sealed, least-privilege system service behind a stable Binder/AIDL contract ("stubs" as interfaces), plus hardware attestation — not a pre-kernel implant.

This brief maps each of the Operator's named ideas to a realistic layer, records what the GPT history actually said, states device support honestly (including Motorola), and sets a three-phase roadmap that does not throw away GrapheneOS's monthly security updates.

---

## 2. Device support — Motorola, and what is official today

### 2.1 Motorola: partnership, not shipping support

GrapheneOS has **not** launched official support for any current Motorola phone (as of 2026-11-12).

What happened is a **long-term partnership announced at MWC 2026** (GrapheneOS Mastodon post 2026-03-02; Motorola media briefing around 2026-03-01). Motorola and the GrapheneOS Foundation said they will collaborate on *future* devices engineered to meet GrapheneOS's hardware and update requirements, and Motorola will also fold a subset of GrapheneOS ideas into Motorola's *own* OS (a separate track).

GrapheneOS's own clarification (Mastodon thread, 2026-03-02):

- Support will be a **specific subset** of Motorola devices, starting with 2027 flagships — "similar to the current-generation Motorola Signature, Motorola razr fold and Motorola razr ultra," because those are the 2027-class devices expected to meet the requirements, including expected update length and **hardware memory tagging (MTE)**.
- The **2026** Motorola Signature and Razr Fold are "close to meeting our requirements but not quite there." GrapheneOS "would have liked to support the 2026 devices but there wasn't enough time and Qualcomm's MTE support wasn't ready yet."
- "There's a lot of work to do for the next generation devices supporting GrapheneOS." Official support "has to be 2027."
- Lower-end devices can follow later, as updates and security features trickle down. Most Motorola SKUs will never meet the bar.

**Implication for this project:** Heimdall OS can be *custom to the devices* that actually have a GrapheneOS device tree and a trustworthy verified-boot story. Today that is Pixels. A Motorola port becomes realistic only after GrapheneOS itself supports those 2027 flagships (device kernel, firmware, drivers, SELinux, MTE, update pipeline). Phase 1 artifacts (launcher, Heimdall app, theme) will port. A Phase 2/3 fork for Motorola cannot be honestly scheduled against a phone that does not yet exist and is not yet in the GrapheneOS tree.

The Operator already treats a **Pixel 9 on GrapheneOS** (`GraphenePixel9`) as a live mobile node in vault status blocks from 2025 (e.g. "T7 Encryption and Setup," 2025-05-02; "Memory sync summary," 2025-09-03). That is the correct Phase 1 target.

### 2.2 Official GrapheneOS production devices (2026-11-12)

Source: [GrapheneOS FAQ — Which devices are supported?](https://grapheneos.org/faq) and [Releases](https://grapheneos.org/releases). Codenames also listed on [Build](https://grapheneos.org/build). All current official production targets are Google Pixels:

| Device | Codename |
|--------|----------|
| Pixel 10a | stallion |
| Pixel 10 Pro Fold | rango |
| Pixel 10 Pro XL | mustang |
| Pixel 10 Pro | blazer |
| Pixel 10 | frankel |
| Pixel 9a | tegu |
| Pixel 9 Pro Fold | comet |
| Pixel 9 Pro XL | komodo |
| Pixel 9 Pro | caiman |
| Pixel 9 | tokay |
| Pixel 8a | akita |
| Pixel 8 Pro | husky |
| Pixel 8 | shiba |
| Pixel Fold | felix |
| Pixel Tablet | tangorpro |
| Pixel 7a | lynx |
| Pixel 7 Pro | cheetah |
| Pixel 7 | panther |
| Pixel 6a | bluejay |
| Pixel 6 Pro | raven |
| Pixel 6 | oriole |

Notes from the same FAQ / build pages:

- Carrier-locked US devices may not allow unlocking; unlocked hardware is required.
- Newer generations have stronger hardware (Titan M2, MTE on Pixel 8+, improved firmware). GrapheneOS recommends Pixel 8–10 as development devices. Hardware memory tagging is **not portable** to a SoC that lacks it.
- Pixel 6 and Pixel 6 Pro sit at the end of Google's 5-year window (FAQ lists October 2026). Extended support, if any, is a stopgap — do not design a long-lived fork around them.
- GrapheneOS is not a Generic System Image; it requires kernel and device-support changes. "Just flash a system image on a Motorola" is not a supported path.

### 2.3 Sources (Motorola and devices)

- GrapheneOS announcement: <https://grapheneos.social/@GrapheneOS/116159602850585685> (2026-03-02) and follow-up clarifications at <https://grapheneos.social/@GrapheneOS/116159651541677008>
- Motorola / MWC writeup: <https://motorolanews.com/motorola-three-new-b2b-solutions-at-mwc-2026/>
- Secondary reporting: <https://9to5google.com/2026/03/01/motorola-confirms-grapheneos-partnership-for-a-future-smartphone-porting-features/>, <https://www.theverge.com/gadgets/887769/grapheneos-and-motorola-collaboration-could-lead-to-more-secure-smartphone-options>, <https://www.theregister.com/software/2026/03/02/motorola-partners-with-grapheneos-for-future-phones/5160849>
- Supported devices and trademark: <https://grapheneos.org/faq>, <https://grapheneos.org/faq#trademark>
- Releases and build: <https://grapheneos.org/releases>, <https://grapheneos.org/build>
- Auditor / attestation: <https://attestation.app/about>, <https://grapheneos.org/articles/attestation-compatibility-guide>

---

## 3. What the Operator's history actually means

Searched: ChatGPT vault FTS at `/workspace/chatgpt-vault/index/vault.sqlite3` (183 conversations, 32,585 messages), Venice reclaim packs under `/workspace/venice-vault`, and Command Hub (`/workspace/command-hub-publish`) Heimdall / Ghostlight / Black Aurora modules. No secrets are reproduced here. Conversation titles and dates are citations, not raw dumps.

### 3.1 BlackFrame

In "Ops Boot Sequence Check" (2025-05-07) BlackFrame is named as a **secure, zero-light UI layer — "blacksite + framework"**: stealth-layered containment, framework-ready (a deployable architecture, not just a skin), with modules such as `BlackFrame/Core`, `BlackFrame/Link`, `BlackFrame/SigmaRelay`. "Autonomy Layer Deployment" (2025-05-07) treats BlackFrame as the Command Hub autonomy repository. "GHOSTFRAME CUSTOM OS BLACKFRAME GHOSTCORE" (2025-08-04) and the "OS hardening" threads (2025-08-02, 2025-08-06) apply that language to a **custom Windows 11 ISO** (boot.wim / install.wim, WinPE Heimdall intro, BlackFrame motif / GHOSTLIGHT field-ops seal, monospaced fonts, sigil banner) aimed at Lenovo P16 / P14 and an ASUS desktop — not Android. A later vault digest ("Secret Menu Recon," 2025-09-14) also used "BlackFrame" for a **WinPE-style field-diagnostics** image, distinct from a daily-driver OS. The September 2026 reclaim pack (`GHOSTLIGHT_GHOSTCORE_V0_IDEAS.md`) kept BlackFrame as a **hardened dark-mode aesthetic** and explicitly parked a full custom OS as a future item.

**For Heimdall OS:** BlackFrame is the visual and interaction language — monochrome classified terminal, cyan neon night-ops, Ghostlight HUD (scanlines, corner brackets, UTC, radar) already shipped in Command Hub Kepler presets (`Ghostlight`, `Black Aurora`). It is the theming and launcher layer, not a second kernel.

### 3.2 GhostLight / ghostlight.core / GhostCore

Vault status blocks (e.g. "T7 Encryption and Setup," 2025-05-02; "Memory sync summary," 2025-09-03) list **`GHOSTLIGHT.CORE` as an operator-only, signature-locked "CODEX NODE" with no external access**, alongside `GHOSTNODE.CORE` and a "GhostLight OS" desktop node. "Mission Node Structuring" (2025-07-22) calls GhostLight.CORE a **sovereign cognition interface** — a local, sandboxed AI lab (local models, vision, memory plugins, MCP-style endpoints) sitting under Command Hub, not a cloud agent. The 2025-08-04 GHOSTFRAME thread asked for a **vault/codex listener** the OS and Heimdall AI can hook, plus an air-gapped sync layer across machines. Command Hub today already has the Ghostlight Vault MCP module, Ghostlight Control Panel, and Venice `ghostlight` character packs.

**For Heimdall OS:** `ghostlight.core` is the on-device, **offline-by-default** cognition and vault component — local model, local index, Binder API — not a network backdoor and not a pre-boot firmware blob.

### 3.3 Heimdall, and the "stub"

Heimdall / Heimdallr is the **watchful-eye guardian**: HOFUD gate, perimeter integrity, mimic challenge, "Steady Flame," operator-side (not surveillance *of* the Operator). Venice pack `CHUNK_02_HEIMDALLR.md` (2026-09-24) and Command Hub's `lib/heimdall/` (consciousness-guardian, eyes-only logs, handshake) plus `/heimdall` consoles already encode this. GraphenePixel9 appears in the same node mesh as `Heimdallr_P14`.

The phrase **"Heimdall stub"** in the vault is more specific and more dangerous if taken literally. In "OS hardening sync" (2025-08-02) ChatGPT defined a **Kernel Stub** as a "lightweight monitoring/injection tool that sits *adjacent* to the Windows kernel, hooks into system calls or behaviors, and logs / defends / alerts / mutates accordingly. This is where GhostNode Heimdall comes to life." Follow-ups offered obfuscation, USB cloaking, and `SetupComplete.cmd` injection. In "Memory sync three" (2025-09-07) the same idea is called the **"GhostLight Bootloader (Heimdall stub)" for live OS branding**. The 2025-08-04 GHOSTFRAME thread wanted a Heimdall intro payload on PE boot (ASCII banner, diagnostics, "memory resonance scan").

**For Heimdall OS:** keep the *intent* (early, always-on integrity watcher + branding + companion). Discard syscall hooking, mutation, and stealth injection — that is rootkit-shaped and would fight GrapheneOS, not extend it. The realistic "stub layer" is a **stable AIDL/Binder interface** implemented by a privileged system service, started at `init`, attested at boot, with a userspace companion and optional later LSM hooks behind the same stubs.

### 3.4 Bootkits, "before the kernel," Z77B

Vault talk of bootkits and pre-boot is almost entirely **Windows / UEFI / WinPE** (BIOS config on the P16, custom `boot.wim`, Secure Boot language). There is no designed Android pre-kernel Heimdall in the history. **Z77B** ("QUANTUM MEMORY ORCHESTRATION :: Z77B SYNC" and Venice zeta-anchor notes) is a **symbolic memory-orchestration protocol**, not a hardware security module and not a signing key. It must not be baked into a bootloader or treated as auth.

### 3.5 Already on the phone side

Command Hub already has pieces Phase 1 should reuse, not reinvent: Black Aurora portal and visual system; Ghostlight Vault; Heimdall handshake and eyes-only logs; the **PWA device bridge** (`/companion`, WebRTC, telemetry — "this is your device and your hub," not a covert implant); the **Termux companion** (operator-deck scripting, health ping, audit peek). The on-device OS should speak those contracts.

---

## 4. Layer map — idea to realistic placement

```
┌─────────────────────────────────────────────────────────────────┐
│  YOU CANNOT PUT HEIMDALL OR AN AI HERE                          │
│  Boot ROM (SoC, fuse-pinned OEM keys)                           │
│  SoC / Titan M2 (Pixel) firmware  — OEM-signed, anti-rollback   │
│  Bootloader (abl / Android bootloader) — OEM-signed             │
└────────────────────────────┬────────────────────────────────────┘
                             │ verifies vbmeta with the LOCKED key
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  WHAT ACTUALLY STOPS BOOTKITS                                   │
│  Android Verified Boot (AVB 2.0) + locked bootloader            │
│  vbmeta signs boot, init_boot, vendor_boot, dtbo, system,       │
│  vendor, product, …  Rollback indexes. SelfSigned state when    │
│  the device is locked to YOUR keys (fork) or GrapheneOS keys.   │
└────────────────────────────┬────────────────────────────────────┘
                             │ kernel is already measured and running
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  PHASE 3 (optional, careful)                                    │
│  GrapheneOS kernel + existing hardening (do not strip)          │
│  Optional: extra LSM hooks, integrity measurement, eBPF         │
│  observers — loadable only from the verified image              │
└────────────────────────────┬────────────────────────────────────┘
                             │ init (first userspace)
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  PHASE 2 — THE REAL "STUB LAYER"                                │
│  init.rc: heimdalld privileged system service                   │
│  AIDL stubs (integrity, attestation, companion, vault, policy)  │
│  SELinux domain, no untrusted_app raw access                    │
│  Hardware keystore attestation (Auditor-style, SelfSigned)      │
│  Boot animation / splash (branding — after kernel, not before)  │
└────────────────────────────┬────────────────────────────────────┘
                             │ Binder
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  PHASE 1 — SHIPS ON STOCK GRAPHENEOS, NO REFLASH                │
│  BlackFrame launcher + SystemUI-like shell (user app)           │
│  Heimdall companion app (local model, sandbox, no net default)  │
│  Optional use of GrapheneOS Auditor alongside ours              │
│  Bridge to Command Hub / Vercel (explicit, operator-initiated)  │
│  Wallpapers, fonts, icon pack, boot animation only after Phase 2│
└─────────────────────────────────────────────────────────────────┘
```

### 4.1 Verified Boot / AVB — what actually stops bootkits

On a Pixel, the immutable root of trust is in hardware. The SoC boot ROM verifies OEM-signed firmware (including anti-rollback fuses). The Titan M2 (Pixel 6 and later) is a separate secure element with its own root of trust, tied into Weaver (disk-encryption throttling) and the hardware keystore. **pKVM** (protected KVM, Pixel 7/8/9/10) gives a hardware-isolated virtual machine for payloads that must not share a kernel with the rest of the OS — a possible later home for a high-assurance measurement helper, *not* for a general AI companion.

Android Verified Boot then measures the Android images. With the bootloader **locked**:

- The device will only boot images whose `vbmeta` is signed by the key stored in the unlock/lock state (GrapheneOS's key on an official install; **your** key on a fork).
- Tampered boot, kernel, ramdisk, or system partitions fail verification and will not boot (or boot into a clearly untrusted state, which must be treated as failure).
- Rollback protection stops an attacker from flashing a known-vulnerable older image.
- Hardware key attestation reports `deviceLocked`, `verifiedBootState` (`Verified` or `SelfSigned`), the **verified-boot key fingerprint**, and the OS / patch level. GrapheneOS Auditor ([attestation.app](https://attestation.app/about)) already implements TOFU pairing, local QR audit, and optional scheduled remote audit. A fork in `SelfSigned` state must publish its verified-boot fingerprint and, if we want Auditor compatibility, get that fingerprint into Auditor / attestation.app — or ship our own auditor that pins *our* key.

**Fork requirements (Phase 2):** generate and *protect* a signing-key set (AVB, OTA certs, APK / apex signing). Flash, then **re-lock** the bootloader. Run `user` builds, not `userdebug`/`eng`, for anything that leaves the lab. Operate an **OTA server** so the device does not rot on an old patch level. Losing the keys, or leaking them, is a fleet-wide compromise.

This is the bootkit defense. There is no additional "Heimdall before the kernel" that improves on a locked, correctly signed AVB chain. Extra code in the boot path is usually more attack surface.

### 4.2 What cannot run "before the kernel"

| Wish | Reality |
|------|---------|
| Bake Heimdall AI into the phone before the kernel loads | The boot ROM and bootloader are OEM-signed. Third-party code does not run there. An AI model cannot. |
| Replace Pixel firmware / Titan M2 firmware with Heimdall | Not available to a GrapheneOS fork. Firmware stays vendor-signed. |
| Custom bootloader on Pixel with locked AVB | The Android bootloader remains Google's. You choose the **vbmeta key** after unlock, then relock. You do not ship a replacement Boot ROM. |
| "Stubs baked in before kernel" to catch bootkits | Bootkits are caught by AVB + lock state + hardware RoT, which already run before the kernel. Stubs are userspace (and maybe LSM) contracts after that. |
| Boot animation / Heimdall splash as pre-kernel | `bootanimation.zip` and any splash run **after** the kernel and `init` start `surfaceflinger` / `bootanim`. Fine for branding; not a security boundary. |
| Z77B / harmonic locks as firmware auth | Persona markers only. Using them as real keys would be insecure and would put mythology in the TCB. |

### 4.3 Kernel hardening, LSM, eBPF, integrity measurement (Phase 3)

GrapheneOS already ships a hardened kernel: hardened memory allocator, CFI, PAN/PXN, kernel Memory Tagging (where hardware allows, Pixel 8+), tightened ioctl and driver surface, and more. **A fork must rebase onto GrapheneOS tags monthly.** Diverging the kernel and failing to merge upstream is the usual way "hardened forks" become less secure than the parent.

Honest Phase 3 options, all optional, all behind review:

- **Keep GrapheneOS kernel policy; add a small LSM** (or extend an existing one) that enforces Heimdall-specific invariants already expressible in SELinux where possible. Prefer SELinux policy (Phase 2) over new kernel code.
- **Integrity measurement:** record hashes of loaded modules, critical `init` services, and dm-verity status; expose them to `heimdalld` via a narrow ioctl or securityfs. Linux IMA/EVM is a known pattern; Android integration is non-trivial and must not break verified boot.
- **eBPF observers** for syscall *telemetry* (not mutation) from a privileged, signed program, loaded only from the verified image, with a hard deny on untrusted_app installing probes.
- **pKVM** isolated verifier for attestation helpers, if the product needs a measurement plane that is not the host kernel. Research-grade; not Phase 1.

**Out of scope / refused:** kernel syscall table hooking, "mutating" syscalls, stealth obfuscation, hiding from forensic tools, unsigned loadable modules, and anything that weakens GrapheneOS mitigations for the sake of a companion. Those are rootkit techniques. Heimdall is a guardian *with* the Operator, not an implant.

### 4.4 Privileged Heimdall system service — the realistic stub layer (Phase 2)

`heimdalld` is a native or Java system service, started from `init.rc` after the verified partitions are mounted, running in its own SELinux domain (e.g. `heimdall_service`). It is the Watchful Eye in software:

- **Integrity:** read verified-boot state, dm-verity, SELinux enforcing, OEM-unlock allowed, ADB status, loaded kernel / module measurements; emit a structured "gate" status (aligned with the existing local handshake metaphor: gate open to the Operator, `lattice_sync` always false).
- **Attestation:** generate / use a hardware-backed keystore key with key attestation (StrongBox where present). Pairing is Trust-On-First-Use, Auditor-style: another device or a self-hosted attestation endpoint, QR or scheduled. Pin *this device's* key; also check `verifiedBootKey` against *our* published fingerprint. Do not invent a new crypto religion; follow [GrapheneOS attestation guidance](https://grapheneos.org/articles/attestation-compatibility-guide).
- **Policy:** expose allowlisted queries to the companion and to the launcher over **AIDL stubs**. The stub is the contract (`IHeimdallIntegrity`, `IHeimdallAttest`, `IHeimdallCompanion`, `IGhostlightVault`). Implementations can deepen from Phase 1 (app-level, no privileged UID) to Phase 2 (system UID) to Phase 3 (LSM) without breaking clients.
- **Eyes-only logs:** local, operator-visible, encrypted at rest with a hardware-bound key, never exfiltrated by default. Matches Command Hub `lib/heimdall/eyes-only.ts` intent.
- **Not:** a remote kill switch, a hidden channel, surveillance of the Operator, or a lattice sync.

**Phase 1 stand-in:** a normal GrapheneOS user app with the same AIDL-shaped API implemented in-process (or via a bound service in the same app), plus the official Auditor app beside it. Same UX, weaker guarantees, zero reflash.

### 4.5 SELinux

GrapheneOS inherits and tightens AOSP SELinux. A Phase 2 service that is not confined is a downgrade.

- New `heimdall_service` domain; never `unconfined`.
- Narrow allow rules: read attestation/verity properties, talk to keystore, write its own data dir, serve Binder to specific client domains (`heimdall_app`, `heimdall_companion`).
- `untrusted_app` does not get the privileged interface. If a third-party app needs a public status, expose a deliberately reduced permission (`HEIMDALL_READ_STATUS`) with no measurement or key access.
- The companion's local model runtime gets its own domain: files for the model weights, no network (`neverallow` net), no raw device access.
- Policy is compiled into the verified image; not loadable from userdata.

### 4.6 On-device AI companion (ghostlight.core)

This is the sovereign cognition piece, not a cloud Grok/ChatGPT.

- **Local small model** only by default (on-device Gemma / Llama / Phi-class via MediaPipe LLM Inference, llama.cpp, or similar — size chosen so a Pixel 9 class device can run it without a server). Weights live on `/data` or a dedicated partition, hashed and checked by `heimdalld` before load.
- **Sandboxed:** isolated process, dedicated SELinux domain, **no network permission by default.** Optional, operator-initiated bridge to Command Hub / Vercel / a self-hosted Ollama (Tailscale), behind an explicit toggle and a visible indicator. No silent "AI relay."
- **Role:** watchful companion — explain integrity status, search the on-device Ghostlight vault, operator notes, help navigate the BlackFrame shell. Hand-offs (AXIOS, EchoNexus, etc.) stay persona-level in the Command Hub, not baked into the TCB.
- **Not in the TCB for boot.** A compromised companion must not be able to unlock the device, re-sign images, or disable verified boot. It is a client of `heimdalld`, not its supervisor.
- Voice / vision are optional later and stay inside the same sandbox (on-device STT/TTS). Camera and mic require the normal Android permission prompts; this is the Operator's device, not a covert implant (same honesty rule as the existing PWA companion bridge).

### 4.7 Theming path — keep the code, change the look

GrapheneOS's security model is the product; the AOSP / Graphene UI is not sacred. The clean path is overlays and a launcher, not a fork of every SystemUI code path (which becomes a merge nightmare).

| Element | Mechanism | Phase |
|---------|-----------|-------|
| Home, recents, app grid, operator deck, vault search, map HUD | Custom **launcher** (user app on stock GOS; privileged / default home in a fork) | 1, then 2 as default |
| Status bar, nav, QS tiles, lock screen accents | **Runtime Resource Overlays (RRO)** on SystemUI / Settings; or a thin SystemUI fork only where RRO cannot reach | 2 |
| Boot animation | `bootanimation.zip` in the product partition (Black Aurora / Ghostlight) | 2 |
| Wallpapers, lock-screen clock, fonts (Inconsolata / Fira Code / existing hub mono) | product packages + font.xml; user-installable in Phase 1 | 1 / 2 |
| Accent palette | Hub language already specified: deep background (`#0E0F1B` class), cyan primary (`#00E4E8` class), monochrome classified briefing, Ghostlight HUD chrome (CRT scanlines, corner brackets, UTC). Respect `prefers-reduced-motion`. | 1 |
| Settings "About" | **Must say** "Heimdall OS (working name), based on GrapheneOS," with upstream version/tag and *our* build fingerprint. No GrapheneOS logo, no GrapheneOS name as the product name. | 2 |
| Default apps | Launcher, Heimdall companion, Auditor (or our auditor), Vanadium remains the browser unless there is a strong reason — do not replace hardened apps with weaker ones for theming. | 2 |

Magisk, LSPosed, "theme engines" that require a patched or unlocked boot image, and any module that disables dm-verity are **incompatible** with the security goal. If a look cannot be achieved with RRO + launcher + product packages, it waits.

### 4.8 Bridge to Command Hub and Vercel

The phone is a node, not a thin client that dies without the mothership.

- **On device first.** Vault search, integrity status, companion chat work offline.
- **Operator-initiated link** to the Command Hub (self-hosted or Vercel deploy) over HTTPS, preferably via Tailscale / a private path. Reuse the existing **PWA device bridge** (`/companion`) and **Termux companion** contracts: pairing token, session tickets, allowlisted actions, no shell, no ladder-gated offensive tools from the phone OS.
- Mutual identity: hub can demand a fresh hardware attestation (`SelfSigned` + our vbmeta fingerprint + app signing cert) before treating the phone as a trusted node. The phone must be able to refuse.
- Ghostlight Vault MCP stays on the hub / workstation unless a reduced on-device index is explicitly installed. Do not ship the operator's ChatGPT vault onto the phone by default.
- `SECURE_MODE` and token rules already documented in `docs/COMPANION_BRIDGE.md` apply.

---


### 4.9 Heimdall companion as the system Assistant (Phase 1 stub)

On stock GrapheneOS the Assistant gesture (long-press home, corner swipe, or the role assigned under Settings → Apps → Default apps → Digital assistant app) is just the **ASSIST** intent / Voice Interaction role. It does not have to be a cloud assistant.

**Phase 1 (sideload, this tree):** `heimdall-companion` registers itself as a candidate assistant so the Operator can point the gesture at the *local* companion, not at ChatGPT or any other network agent.

- Declare a `VoiceInteractionService` (`android.permission.BIND_VOICE_INTERACTION`) plus a session, and an activity for `android.intent.action.ASSIST` / `android.intent.category.DEFAULT`.
- The session opens the companion's on-device UI (integrity, vault search entry, notes). It does **not** ship screen, clipboard, or notification text off-device. Network stays off unless the existing opt-in hub sync is already enabled by the Operator.
- GrapheneOS will list the app under the assistant role after sideload; the Operator selects it. We do **not** silently take the role.
- Making Heimdall the *factory* default assistant (pre-set in a product overlay) is **Phase 2** (fork). Phase 1 is "can be chosen."

Code stub (companion module, package `llc.singularitydefense.heimdall.companion.assist`):

```
// HeimdallVoiceInteractionService : VoiceInteractionService
//   onReady() — no network; bind only the local session
// HeimdallAssistSession : VoiceInteractionSession
//   onShow() / onHandleAssist() — present the companion pane; discard
//     AssistStructure if the Operator has not opted into on-device use;
//     never upload it
// AndroidManifest:
//   <service android:permission="android.permission.BIND_VOICE_INTERACTION"
//            android:exported="true">
//     <intent-filter>
//       <action android:name="android.service.voice.VoiceInteractionService"/>
//     </intent-filter>
//     <meta-data android:name="android.voice_interaction"
//                android:resource="@xml/voice_interaction"/>
//   </service>
//   <activity>
//     <intent-filter>
//       <action android:name="android.intent.action.ASSIST"/>
//       <category android:name="android.intent.category.DEFAULT"/>
//     </intent-filter>
//   </activity>
```

Cloud ChatGPT as the system Assistant is refused: it would leak phone context. See `docs/ASSISTANT-ROLE.md`.

### 4.10 GhostShell — multi-user / work-profile setup (Phase 1 doc + ADB script)

GrapheneOS already supports multiple users. Historically the Operator named a dedicated Linux/Termux user **GhostShell**. This is a **sideload runbook**, not a pre-created system user (that would be a fork).

**Phase 1 deliverable:** `docs/GHOSTSHELL-PROFILES.md` and `docs/scripts/ghostshell-setup.sh` — an Operator-run `adb` script that:

1. Creates a **secondary user** (daily-driver stays the owner) named GhostShell: `adb shell pm create-user GhostShell`.
2. Optionally a **work profile** on the owner (`pm create-user --profileOf 0`, only where GrapheneOS allows it without a Device Policy Controller we do not ship). If managed-profile creation fails, the script reports that honestly and falls back to a secondary user.
3. Installs Termux (and Termux:API / Widget, from a verified APK the Operator provides — we do not fetch random APKs) **into that user only**: `adb --user $ID install …`, then `am start --user $ID`.
4. Does **not** enable root, ADB root, or any Magisk path. The script is user-space `adb` only.
5. Prints the new user id and how to switch: Settings → System → Multiple users, or `am switch-user`.

A factory-precreated GhostShell user or a Device Owner policy is Phase 2. ProtonVPN, RethinkDNS, and the Termux field kit (proot-distro sidecar, storage bridge) are installed *inside* the profile by the Operator; the script only documents the commands.

### 4.11 GrapheneBridge — hub-side device module (Phase 1)

Command Hub already has a **PWA device bridge** (`/companion`) and a CCTV wall. The history asked for a first-class **GrapheneBridge / PhoneSuite** module. This is **host-side + opt-in on the phone**, still Phase 1, still no remote unattended shell.

**Scope (stock GrapheneOS, Operator-initiated):**

| Function | How | Honesty |
|----------|-----|---------|
| **scrcpy mirroring** | Workstation runs official `scrcpy` against a USB- or TCP-authorized `adb` session the Operator starts. Hub UI can launch/embed the viewer. | The phone must have USB debugging authorized; GrapheneOS will prompt. No hidden daemon. |
| **Verified APK push** | Hub computes a SHA-256 (and optional `apksigner` / AppVerifier check) of an Operator-chosen APK, then `adb install` only if the hash matches a pinned expected digest. | We never pull APKs from unofficial mirrors. Accrescent / Obtainium / official sites are the supply chain (see §4.12). |
| **Opt-in camera feed to the CCTV wall** | Reuse the existing PWA companion camera path (`docs/COMPANION_BRIDGE.md`): HTTPS, pairing token, Operator starts the bodycam on the phone, hub viewer at `/companion/hub-view`. | Default is **off**. No background camera, no silent mic. Same honesty rule as the existing bridge. |

Out of scope: unattended remote shell, any ladder-gated offensive tool, and anything that weakens GrapheneOS debugging prompts. See `docs/GRAPHENE-BRIDGE.md`.

### 4.12 Recommended app stack (stock GrapheneOS)

Install from official or verified channels only (Accrescent, Obtainium with pinned upstream, AppVerifier, the GrapheneOS App Store, or a trusted F-Droid repo such as the official or Calyx repo). **Not** APKPure-style mirrors, **not** unofficial Obsidian builds, **not** a CalyxOS/DivestOS switch — GrapheneOS stays the OS.

| Role | Recommendation |
|------|----------------|
| Browser | **Vanadium** (keep; do not replace for theming) |
| Attestation | **GrapheneOS Auditor** (`app.attestation.auditor`) — real hardware checks; our companion deep-links, it does not replace Auditor |
| App stores / supply chain | **Accrescent**, **Obtainium**, **AppVerifier**; F-Droid or **Droid-ify** with explicit repos |
| Backup | **Seedvault** (GrapheneOS default) — used by the clean-clone runbook |
| Password / keys | **KeePassDX** (or the Operator's existing hardened store) |
| Keyboard | **OpenBoard** (or the GrapheneOS default) |
| Notes | **Official Obsidian** (Play-or-upstream; plugins only on official builds) |
| VPN | **Proton VPN** official app; optional Termux/CLI in the GhostShell profile |
| Firewall / DNS | **RethinkDNS** (per-app); Vanadium JS / fingerprint protections stay on |
| Terminal | **Termux** + Termux:API / Widget / Float, in the GhostShell profile; Command Hub's Termux companion is the hub contract |
| Play services | Optional **sandboxed Google Play** (GrapheneOS) or Play removed — Operator choice; Heimdall itself is Play-free |
| This project | BlackFrame / Cerberus Control **launcher**, **Heimdall companion**, Auditor beside them |

DivestOS / Mull are discontinued and are not on this list. Details: `docs/APP-STACK.md`.

### 4.13 Clean-clone rebuild runbook (Phase 1)

If a GrapheneOS handset is compromised, lost, or physically broken, stand up a **sibling device** without dragging identity risk. This is a runbook, not a baked-in device identifier (baking IDs into a fork would be the wrong direction).

Documented in `docs/CLEAN-CLONE.md`:

1. New or wiped Pixel from the supported list (§2.2); unlock and flash **current official GrapheneOS** (not a stale fork).
2. New owner profile; do **not** copy a possibly-compromised user image. Create GhostShell as a fresh secondary user (§4.10).
3. Restore **only** from Seedvault and/or a **known-good** encrypted USB vault the Operator trusts. Do not restore from a handset that was the incident source.
4. New eSIM / new carrier profile where the old line may have been involved; do not migrate a suspect SIM as the sole identity.
5. Reinstall the app stack (§4.12) from official channels; verify APKs (AppVerifier / GrapheneBridge push).
6. Sideload this project's launcher and companion; re-pair Command Hub with a **new** token; take a fresh Auditor attestation baseline.
7. Re-lock the bootloader; confirm Verified Boot / Auditor before treating the phone as a trusted node.

---
## 5. Build requirements (Phase 2+)

From the official [GrapheneOS build guide](https://grapheneos.org/build), a full fork is a serious engineering operation:

| Item | Official baseline |
|------|-------------------|
| Host OS | x86_64 Linux: Arch, Debian 12 (bookworm), Ubuntu 24.04 LTS or 24.10 |
| RAM | 32 GiB or more |
| Source tree | 136 GiB+ for a standard `repo` sync with history; 90 GiB+ lightweight |
| Build artifacts | 100 GiB+ additional free space for a typical full-device user build |
| Tools | `repo`, `git`, `gnupg`, `openssh`, `yarn`, `zip`, `rsync`, Python 3 |
| Time | many hours per device target, per tag |
| Keys | AVB / vbmeta, OTA signing, APK/apex — generated offline, backed up on air-gapped media, never in git |
| OTA | you must run an update server (and a signed metadata chain) or the device will miss GrapheneOS/AOSP security patches |

Practical implications:

- Develop against one current Pixel (Pixel 9 / 9 Pro / 8–10 class). Do not promise a matrix of SKUs until the OTA pipeline is boring and reliable.
- Track GrapheneOS release tags; rebase frequently. A beautiful theme on a two-month-old tag is a security defect.
- Emulator (`sdk_phone64_x86_64`) is for UI and service work only — it is not a security stand-in (GrapheneOS says emulator targets lack full updates and baseline features).
- Disk, machine, and on-call OTA duty are the real cost. The launcher in Phase 1 does not require any of this.

---

## 6. Licensing, trademark, and naming

- **GrapheneOS code** may be forked and redistributed under its OSI licenses. Commercial use is allowed. Credit and license notices stay intact.
- **The GrapheneOS name and logo are trademarks** (US registrations 90746220 and 90746226; see [FAQ — name and logo](https://grapheneos.org/faq#trademark)). Derivatives that are published **must replace GrapheneOS branding with their own**. It must be clear the result is a **distinct OS based on GrapheneOS**. Forks "are not GrapheneOS itself and should not be presented that way."
- An "unofficial GrapheneOS build" means *unmodified official sources* with only the update-server URL changed. This project, with theme, service, and companion changes, is **not** that. It is a distinct OS.
- Do not claim endorsement, partnership, or "official" status with the GrapheneOS project. The Motorola partnership is *theirs*, not ours.
- **Working product name:** Heimdall OS (Singular/ty Defense Solutions). Final name is the Operator's choice (BlackFrame, Ghostlight, etc. are all historically loaded). Whatever it is, Settings, boot animation, OTA metadata, and Auditor display strings use *that* name, plus "based on GrapheneOS," plus the upstream tag.
- **Our new code** (launcher, `heimdalld`, companion, this document): Apache-2.0, copyright and credit **Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC.**

---

## 7. Phased roadmap

### Phase 1 — theme, launcher, Heimdall app on stock GrapheneOS (recommended start)

**No reflash. Security model stays GrapheneOS's.** Sideload (or install via the Operator's preferred app source) on the existing Pixel 9 (or any supported Pixel already on GrapheneOS):

1. **BlackFrame launcher** — default-home optional, Ghostlight / Black Aurora HUD, operator deck, vault-search entry, map/HUD chrome consistent with Command Hub Kepler presets, reduced-motion support.
2. **Heimdall companion app** — local small model, no network by default, integrity *view* (what Android and Auditor already expose), on-device notes/vault, the same stub-shaped API we will later bind to `heimdalld`.
3. **Attestation** — use official GrapheneOS Auditor for real hardware checks; our app can deep-link or display "open Auditor" rather than pretending to be the TCB.
4. **Hub bridge** — pair with Command Hub via the existing PWA companion and Termux companion; HTTPS / Tailscale; attestation later.
5. Wallpapers, fonts, icon pack as user-installable resources.
6. **Assistant role:** companion exposes `VoiceInteractionService` + `ASSIST` so the Operator can assign the GrapheneOS assistant gesture to the local Heimdall app (§4.9).
7. **GhostShell** ADB profile script and doc — secondary user / work profile + Termux, no root (§4.10).
8. **GrapheneBridge** contract: scrcpy, verified APK push, opt-in camera to the hub CCTV wall (§4.11).
9. **Recommended app stack** documented (§4.12).
10. **Clean-clone** rebuild runbook (§4.13).

Exit criterion: daily-driver usable on stock GrapheneOS, visually "the hub on a phone," companion useful offline, assistant gesture can be pointed at the companion, zero change to verified boot.

### Phase 2 — forked build, overlays, system service, signed keys

Stand up a GrapheneOS-based tree, product packages, and signing:

- RRO + product overlay for SystemUI / Settings / boot animation / fonts / About strings (correct branding).
- `heimdalld` + SELinux + AIDL stubs; launcher and companion become clients.
- `user` builds, locked bootloader, published vbmeta fingerprint, **OTA server** tracking GrapheneOS tags.
- Self-hosted or Auditor-compatible attestation in `SelfSigned` state.
- Default home = BlackFrame launcher; Vanadium and other hardened apps retained.

Exit criterion: a named Pixel boots locked on *our* keys, attests, receives an OTA, and looks like Black Aurora — and a missed upstream security release is treated as a severity-1 incident.

### Phase 3 — kernel / LSM work (only after Phase 2 is routine)

- Rebase-friendly, minimal LSM or integrity-measurement hooks; eBPF observe-only; optional pKVM helper.
- No syscall mutation, no stealth, no unsigned modules.
- Motorola (or any non-Pixel) only if and when GrapheneOS has official device support and we can follow their device tree, MTE, and firmware update story.

---

## 8. Risks

- **Update debt.** The dominant risk. A fork that trails GrapheneOS by weeks is less safe than stock GrapheneOS with a custom launcher. If we cannot staff OTAs, stay on Phase 1.
- **Key management.** Leaked or lost AVB/OTA keys: either attackers can sign malware the phone will boot, or we cannot ship updates without unlocking (and destroying the trust story).
- **TCB creep.** Putting the AI companion, a network bridge, or symbolic "locks" into the trusted computing base makes a themed OS *weaker*. Keep the companion out of boot and out of the signer.
- **Merge cost.** Heavy SystemUI forks will not rebase cleanly. Prefer RRO and a launcher.
- **Attestation ecosystem.** `SelfSigned` with an unknown key will fail Play Integrity and many bank apps (GrapheneOS already documents this tradeoff). A fork is the same or stricter. Do not promise "all apps will attest."
- **Motorola timeline.** Building against a 2027 unreleased device is speculation. Phase 1 does not wait on it.
- **Trademark / representation.** Shipping something that looks like official GrapheneOS (name, logo, about string) is a legal and ethical problem. Brand clearly.
- **Myth vs. mechanism.** Pre-kernel AI, Z77B-as-firmware, and Windows-style kernel stubs are not mechanisms. Documenting them as such would mislead the Operator and any future contributor.
- **Scope vs. offsec suite.** Command Hub's staged ladder and offsec tools stay on the hub, behind existing gates. They are not baked into a hardened phone OS.

---

## 9. Recommended Phase 1 next step

**Build and sideload the BlackFrame launcher plus the Heimdall companion app onto the existing Pixel 9 running official GrapheneOS.** Keep Auditor for real attestation. Point the companion at the already-shipped Command Hub PWA / Termux bridges when the Operator wants a link; default is local and offline. Do not flash a fork, do not generate AVB keys, and do not touch the kernel until Phase 1 is something the Operator will actually live on.

That delivers the look, the companionship, and the stub-shaped API immediately, without spending the GrapheneOS security model or a 200+ GiB build farm. Phase 2 is justified only after that daily-driver test passes and an OTA plan is real.

---

## 10. Document control

- Path: `/workspace/heimdall-os/ARCHITECTURE.md`
- License: Apache-2.0
- Credit: Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
- Grok Bot is a copilot on this brief, not the AXIOS identity, and not a party to the GrapheneOS or Motorola partnership
- Secrets, PSIDs, signing keys, and lattice claims do not belong in revisions of this file
