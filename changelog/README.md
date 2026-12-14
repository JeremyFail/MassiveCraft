# Changelog

One Markdown file per MassiveCraft suite release. Versioning follows the shared `MassiveSuper` version (all plugins ship together).

## Layout

| File | Purpose |
|------|---------|
| `vX.Y.Z.md` | Stable release notes |
| `vX.Y.Z-alpha-N.md` | Pre-release / alpha notes |
| `README.md` | This guide |

## Writing a release entry

1. Create `changelog/vX.Y.Z.md` on the release branch (or as soon as the version is cut).
2. Put support lines at the top, right under the `#` title:

   `Supported Minecraft: 1.21.4 - 26.4`
    `Supported servers: Paper, Spigot`
    (Minimum Minecraft has stayed `1.21.4`; raise the upper bound when that release adds official support for a newer MC version. Both Paper and Spigot remain supported.)
3. Group changes **by plugin / area** (CreativeGates, Factions, MassiveCore, ...).
4. Prefer one bullet per ticket / feature:
   - **MC-###** - short title
   - **MC-###** - [BUG] short title (for fixes)
   - Sub-bullet: 2-4 plain sentences for players/admins (avoid internal class/API jargon unless it is specific to development API updates for integrating plugins)
5. Include ticket IDs. Going forward, all changes should have a ticket.
6. Keep wording user-facing. Internal cleanups can be a short "Other" note.
7. ASCII only: use `-` not em/en dashes, `->` not arrows, `...` not ellipsis, and straight quotes.
8. When tagging on GitHub, paste (or lightly adapt) the matching changelog file into the Release body.

## Naming

- Stable: `v3.4.3.md` (matches git tag `v3.4.3`)
- Alpha: `v3.4.0-alpha-14.md` (matches git tag `v3.4.0-alpha-14`)

## Index (3.4.x)

| File                                                                                | Notes            |
| ----------------------------------------------------------------------------------- | ---------------- |
| [v3.4.4.md](v3.4.4.md)                                                              | Current          |
| [v3.4.3.md](v3.4.3.md)                                                              |                  |
| [v3.4.2.md](v3.4.2.md)                                                              |                  |
| [v3.4.1.md](v3.4.1.md)                                                              | Hotfix           |
| [v3.4.0.md](v3.4.0.md)                                                              | First stable 3.4 |
| [v3.4.0-alpha-14.md](v3.4.0-alpha-14.md) ... [v3.4.0-alpha-1.md](v3.4.0-alpha-1.md) | Pre-releases     |
