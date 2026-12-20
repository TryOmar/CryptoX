import { discordApi, getCredentials } from '../utils/discordRest.js';

async function main() {
  const { guildId } = getCredentials();
  console.log(`\n[WELCOME] Configuring Welcome Screen for guild ${guildId}...`);

  const channels = await discordApi('GET', `/guilds/${guildId}/channels`);
  const chByName = (name) => channels.find((c) => c.name.toLowerCase() === name.toLowerCase());

  const tasks = [
    ['📜・rules', 'Read the Rules', '📜'],
    ['💎・info', 'Explore CryptoX', '💎'],
    ['🎭・roles', 'Pick Your Roles', '🎭'],
    ['💬・general', 'Say Hi in General', '💬'],
  ];

  const welcomeChannels = tasks
    .map(([name, description, emoji_name]) => {
      const ch = chByName(name);
      return ch ? { channel_id: ch.id, description, emoji_name } : null;
    })
    .filter(Boolean);

  const response = await discordApi(
    'PATCH',
    `/guilds/${guildId}/welcome-screen`,
    {
      enabled: true,
      description:
        'Classical cryptography and steganography, right on your phone. Follow the steps below to get started!',
      welcome_channels: welcomeChannels,
    },
    { reason: 'CryptoX Welcome Screen Sync' }
  );

  console.log(`  ✓ Welcome Screen enabled with ${response.welcome_channels?.length} tasks.`);
  console.log('[WELCOME] Complete.');
}

main().catch((err) => {
  console.error(err.message);
  process.exit(1);
});
