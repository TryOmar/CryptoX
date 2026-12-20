# CryptoX Discord Architect

Modular REST v10 server architect scripts for the **CryptoX** Discord server, following the Joy Ecosystem Gold Standard.

## Setup

1. Create a blank Discord server named **CryptoX**.
2. Invite **Joy#4607** (`CLIENT_ID: 1538247541311930539`) with Administrator permissions.
3. Copy `.env.example` to `.env` (gitignored) and fill in `DISCORD_TOKEN` and `GUILD_ID`.

## Execution Order

```bash
npm run inspect           # Read-only audit of current server state
npm run sync:roles        # Roles, dividers, and hierarchy order
npm run sync:channels     # Categories, channels, and permission overwrites
npm run sync:onboarding   # Enables COMMUNITY mode, upgrades announcements to type 5, configures 4-step Onboarding
npm run sync:welcome      # Welcome Screen with 4 tasks
npm run post:info         # 4-card modular #info suite + action buttons
npm run post:rules        # 4-tenet #rules card with live channel mentions
npm run post:roles        # Self-assignable roles guide
npm run post:servers      # Joy Ecosystem Network directory from servers.json
```

`npm run wipe -- --confirm` performs a clean reset before rebuilding a blank or test server.
