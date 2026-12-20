import { discordApi, generateSnowflake, getCredentials } from '../utils/discordRest.js';

async function main() {
  const { guildId } = getCredentials();
  console.log(`\n[ONBOARDING] Configuring Community mode & 4-step Onboarding for guild ${guildId}...`);

  const [guild, channels, roles] = await Promise.all([
    discordApi('GET', `/guilds/${guildId}`),
    discordApi('GET', `/guilds/${guildId}/channels`),
    discordApi('GET', `/guilds/${guildId}/roles`),
  ]);

  const chByName = (name) => channels.find((c) => c.name.toLowerCase() === name.toLowerCase());
  const roleId = (name) => roles.find((r) => r.name.toLowerCase() === name.toLowerCase())?.id || null;

  const rulesCh = chByName('📜・rules');
  const announcementsCh = chByName('📢・announcements');
  const staffCh = chByName('🛡️・staff');
  if (!rulesCh || !announcementsCh || !staffCh) {
    throw new Error('Missing #📜・rules, #📢・announcements, or #🛡️・staff. Run sync-channels.js first.');
  }

  // Step 1: Enable COMMUNITY mode pointing public_updates_channel_id to private #staff
  // so #announcements can be safely converted to type 5 (Announcement channel).
  const features = new Set(guild.features || []);
  const needsCommunityEnable = !features.has('COMMUNITY');
  const needsUpdatesAnchorMove = guild.public_updates_channel_id !== staffCh.id;

  if (needsCommunityEnable || needsUpdatesAnchorMove) {
    features.add('COMMUNITY');
    await discordApi(
      'PATCH',
      `/guilds/${guildId}`,
      {
        features: [...features],
        rules_channel_id: rulesCh.id,
        public_updates_channel_id: staffCh.id,
        verification_level: Math.max(guild.verification_level || 0, 1),
        explicit_content_filter: 2,
        default_message_notifications: 1,
        preferred_locale: 'en-US',
        description:
          'Classical cryptography, LSB image steganography, secure generators, and trivia for Android.',
      },
      { reason: 'Enable Community mode and anchor updates to private staff channel' }
    );
    console.log('  ✓ COMMUNITY mode enabled (public updates anchored to #🛡️・staff).');
  } else {
    console.log('  = COMMUNITY mode and staff updates anchor already set.');
  }

  // Step 2: Upgrade #announcements to Announcement (type: 5) channel for Direct Mesh crossposting
  if (announcementsCh.type !== 5) {
    await discordApi(
      'PATCH',
      `/channels/${announcementsCh.id}`,
      { type: 5 },
      { reason: 'Convert #announcements to Announcement channel (type 5)' }
    );
    console.log(`  ✓ Converted #${announcementsCh.name} to Announcement (type: 5).`);
  } else {
    console.log(`  = #${announcementsCh.name} is already type: 5.`);
  }

  // Step 3: Default channels visible to every member (10 public channels)
  const defaultChannelNames = [
    '💎・info',
    '📜・rules',
    '📢・announcements',
    '📡・network',
    '🎭・roles',
    '🌐・servers',
    '💬・general',
    '🧩・challenges',
    '💡・feedback',
    '💻・github',
  ];
  const defaultChannelIds = defaultChannelNames
    .map((n) => chByName(n)?.id)
    .filter(Boolean);

  const memberId = roleId('Member');
  if (!memberId) {
    throw new Error('Missing Member role. Run sync-roles.js first.');
  }

  let seq = 1n;
  const opt = (title, description, emoji, roleNames, includeMember = false) => ({
    id: generateSnowflake(seq++),
    title,
    description,
    emoji_name: emoji,
    emoji_id: null,
    emoji_animated: false,
    role_ids: [...roleNames.map(roleId), includeMember ? memberId : null].filter(Boolean),
    channel_ids: [],
  });

  const prompts = [
    {
      id: generateSnowflake(seq++),
      title: 'How do you use CryptoX?',
      single_select: false,
      required: true,
      in_onboarding: true,
      type: 0,
      options: [
        opt('Android User', 'CryptoX app from Google Play', '📱', ['Android User'], true),
        opt('Web Demo User', 'Browser labs on cryptox-x.vercel.app', '🌐', ['Web Demo User'], true),
      ],
    },
    {
      id: generateSnowflake(seq++),
      title: 'Which languages do you speak?',
      single_select: false,
      required: false,
      in_onboarding: true,
      type: 0,
      options: [
        opt('Arabic', 'Arabic-speaking community members', '🌙', ['Arabic']),
        opt('English', 'English-speaking community members', '🌍', ['English']),
      ],
    },
    {
      id: generateSnowflake(seq++),
      title: 'What are you most interested in?',
      single_select: false,
      required: false,
      in_onboarding: true,
      type: 0,
      options: [
        opt('Cryptography', 'Classical and modern cipher methods', '🔐', ['Cryptography']),
        opt('Steganography', 'Hiding text or files inside PNG images', '🖼️', ['Steganography']),
        opt('CTF & Puzzles', 'Cipher challenges and trivia questions', '🧩', ['CTF & Puzzles']),
        opt('Android Dev', 'Kotlin, Material 3, and open-source PRs', '💻', ['Android Dev']),
      ],
    },
    {
      id: generateSnowflake(seq++),
      title: 'Which alerts do you want to receive?',
      single_select: false,
      required: false,
      in_onboarding: true,
      type: 0,
      options: [
        opt('App Releases', 'New Google Play versions and changelogs', '🚀', ['App Releases']),
        opt('Announcements', 'Major CryptoX news and milestones', '📢', ['Announcements']),
        opt('Beta Builds', 'Early testing calls before Play rollouts', '🧪', ['Beta Builds']),
      ],
    },
  ];

  const response = await discordApi(
    'PUT',
    `/guilds/${guildId}/onboarding`,
    {
      prompts,
      default_channel_ids: defaultChannelIds,
      enabled: true,
      mode: 0,
    },
    { reason: 'CryptoX 4-Step Pre-Join Onboarding' }
  );

  console.log(`  ✓ Onboarding enabled: ${response.enabled}`);
  console.log(`  ✓ Pre-join prompts: ${response.prompts?.filter((p) => p.in_onboarding).length}/4`);
  console.log(`  ✓ Default channels: ${response.default_channel_ids?.length}`);
  console.log('[ONBOARDING] Complete.');
}

main().catch((err) => {
  console.error(err.message);
  process.exit(1);
});
