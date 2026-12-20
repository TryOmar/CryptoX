export const config = {
  guildId: process.env.GUILD_ID || '1584007431091130531',
  clientId: process.env.CLIENT_ID || '1538247541311930539',

  colors: {
    emerald: 0x10b981,
    obsidian: 0x111315,
    surface: 0x181b20,
    teal: 0x14b8a6,
    blue: 0x3b82f6,
    sky: 0x38bdf8,
    amber: 0xf59e0b,
    cyan: 0x06b6d4,
    purple: 0x8b5cf6,
    indigo: 0x6366f1,
    slate: 0x99aab5,
    dividerDark: 0x2b2d31,
  },

  symbols: {
    divider: '────────────────────────────────────────',
  },

  brand: {
    name: 'CryptoX',
    tagline: 'Classical cryptography and steganography, right on your phone.',
    description:
      'Free, ad-free, offline-first Android toolkit for learning classical ciphers, hiding text or files inside images with LSB steganography, generating secure random values, and exploring 210 cryptography trivia facts.',
    links: {
      website: 'https://cryptox-x.vercel.app/',
      privacy: 'https://cryptox-x.vercel.app/privacy',
      playStore: 'https://play.google.com/store/apps/details?id=com.omar.cryptox',
      github: 'https://github.com/TryOmar/CryptoX',
      donate: 'https://buymeacoffee.com/tryomar',
    },
  },

  // STRICTLY NO EMOJIS IN ROLE NAMES
  // Listed top-to-bottom in display order.
  roles: [
    // Leadership & Staff (Hoisted)
    { name: 'Founder', color: 0xf59e0b, hoist: true, mentionable: true, permissions: '8' },
    {
      name: 'Admin',
      color: 0x10b981,
      hoist: true,
      mentionable: true,
      permissions: String(
        (1n << 13n) | // ManageMessages
          (1n << 1n) | // KickMembers
          (1n << 2n) | // BanMembers
          (1n << 40n) | // ModerateMembers
          (1n << 34n) | // ManageThreads
          (1n << 7n) // ViewAuditLog
      ),
    },
    {
      name: 'Moderator',
      color: 0x3b82f6,
      hoist: true,
      mentionable: true,
      permissions: String((1n << 13n) | (1n << 40n) | (1n << 34n)),
    },
    {
      name: 'Bot',
      color: 0x06b6d4,
      hoist: true,
      mentionable: false,
      permissions: String((1n << 4n) | (1n << 28n) | (1n << 14n) | (1n << 15n) | (1n << 13n)),
    },

    // Community Tiers (Hoisted except Member)
    { name: 'Supporter', color: 0x8b5cf6, hoist: true, mentionable: false, permissions: '0' },
    { name: 'Beta Tester', color: 0x6366f1, hoist: true, mentionable: false, permissions: '0' },
    { name: 'Member', color: 0x99aab5, hoist: false, mentionable: false, permissions: '0' },

    // Platforms
    { name: '─── PLATFORMS ───', color: 0x2b2d31, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Android User', color: 0x10b981, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Web Demo User', color: 0x38bdf8, hoist: false, mentionable: false, permissions: '0' },

    // Interests
    { name: '─── INTERESTS ───', color: 0x2b2d31, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Cryptography', color: 0x6366f1, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Steganography', color: 0x14b8a6, hoist: false, mentionable: false, permissions: '0' },
    { name: 'CTF & Puzzles', color: 0xf59e0b, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Android Dev', color: 0x3b82f6, hoist: false, mentionable: false, permissions: '0' },

    // Languages
    { name: '─── LANGUAGES ───', color: 0x2b2d31, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Arabic', color: 0x10b981, hoist: false, mentionable: false, permissions: '0' },
    { name: 'English', color: 0x38bdf8, hoist: false, mentionable: false, permissions: '0' },

    // Notifications
    { name: '─── NOTIFICATIONS ───', color: 0x2b2d31, hoist: false, mentionable: false, permissions: '0' },
    { name: 'App Releases', color: 0x10b981, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Announcements', color: 0xf59e0b, hoist: false, mentionable: false, permissions: '0' },
    { name: 'Beta Builds', color: 0x6366f1, hoist: false, mentionable: false, permissions: '0' },
  ],

  // ICON・NAME format, single-concept names, #💎・info first, #🎭・roles & #🌐・servers at bottom of Sanctuary
  categories: [
    {
      name: '⛩️・SANCTUARY',
      readOnly: true,
      channels: [
        {
          name: '💎・info',
          type: 0,
          topic: 'About CryptoX, core features, official links, privacy policy, and support.',
        },
        {
          name: '📜・rules',
          type: 0,
          topic: 'Community guidelines and responsible security etiquette for CryptoX.',
        },
        {
          name: '📢・announcements',
          type: 0,
          upgradeToNews: true,
          topic: 'Official CryptoX Play Store releases, updates, and ecosystem milestones.',
        },
        {
          name: '📡・network',
          type: 0,
          topic: 'Cross-ecosystem release updates followed from sister Joy servers.',
        },
        {
          name: '🎭・roles',
          type: 0,
          topic: 'Guide to self-assignable platforms, interests, languages, and alerts.',
        },
        {
          name: '🌐・servers',
          type: 0,
          topic: 'Explore all official communities across the Joy Ecosystem.',
        },
      ],
    },
    {
      name: '🔐・COMMUNITY',
      readOnly: false,
      channels: [
        {
          name: '💬・general',
          type: 0,
          topic: 'Main lounge for CryptoX users, students, and builders.',
        },
        {
          name: '🧩・challenges',
          type: 0,
          topic: 'Cipher decoding challenges, LSB steganography puzzles, and trivia threads.',
        },
        {
          name: '💡・feedback',
          type: 0,
          topic: 'Bug reports, feature ideas, and Play Store testing feedback.',
        },
      ],
    },
    {
      name: '⚡・DEVELOPMENT',
      readOnly: true,
      channels: [
        {
          name: '💻・github',
          type: 0,
          topic: 'Live repository activity and commits from TryOmar/CryptoX.',
        },
        {
          name: '🛠️・devlog',
          type: 0,
          topic: 'Silent live development pushes across sister Joy Ecosystem repos.',
        },
      ],
    },
    {
      name: '🔊・VOICE',
      readOnly: false,
      channels: [
        { name: '🔊・Lounge', type: 2 },
        { name: '👥・Study', type: 2, userLimit: 2 },
        { name: '🌙・AFK', type: 2 },
      ],
    },
    {
      name: '🔒・STAFF',
      readOnly: false,
      staffOnly: true,
      channels: [
        {
          name: '🛡️・staff',
          type: 0,
          topic: 'Private moderation, community updates anchor, and staff coordination.',
        },
      ],
    },
  ],
};

export const SERVER_BLUEPRINT = config;
