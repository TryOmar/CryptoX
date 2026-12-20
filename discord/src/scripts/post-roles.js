import { config } from '../config.js';
import {
  clearChannelMessages,
  discordApi,
  findChannelByName,
  getCredentials,
} from '../utils/discordRest.js';

async function main() {
  const { guildId } = getCredentials();
  const rolesCh = await findChannelByName(guildId, (c) => c.name.includes('roles'));
  if (!rolesCh) throw new Error('Could not find #🎭・roles channel');

  await clearChannelMessages(rolesCh.id);

  const embeds = [
    {
      color: config.colors.indigo,
      author: { name: 'CRYPTOX • IDENTITY & ALERTS' },
      title: '🎭 Customize Your Profile Roles',
      description:
        'CryptoX uses Discord built-in **Channels & Roles** at the top of the server sidebar.\n' +
        'Update your selections anytime with no bot commands required.\n\n' +
        '**Platforms**\n' +
        '`Android User` • `Web Demo User`\n\n' +
        '**Interests**\n' +
        '`Cryptography` • `Steganography` • `CTF & Puzzles` • `Android Dev`\n\n' +
        '**Languages**\n' +
        '`Arabic` • `English`\n\n' +
        '**Notifications**\n' +
        '`App Releases` • `Announcements` • `Beta Builds`',
      footer: { text: 'Tip: Completing Question 1 automatically grants the Member role' },
      timestamp: new Date().toISOString(),
    },
  ];

  await discordApi('POST', `/channels/${rolesCh.id}/messages`, { embeds });
  console.log(`✓ Posted roles guide embed to #${rolesCh.name} (${rolesCh.id})`);
}

main().catch((err) => {
  console.error(err.message);
  process.exit(1);
});
