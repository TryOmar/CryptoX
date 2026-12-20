import { config } from '../config.js';
import {
  clearChannelMessages,
  discordApi,
  findChannelByName,
  getCredentials,
} from '../utils/discordRest.js';

async function main() {
  const { guildId } = getCredentials();
  const rulesCh = await findChannelByName(guildId, (c) => c.name.includes('rules'));
  if (!rulesCh) throw new Error('Could not find #📜・rules channel');

  const infoCh = await findChannelByName(guildId, (c) => c.name.includes('info'));
  const generalCh = await findChannelByName(guildId, (c) => c.name.includes('general'));
  const challengesCh = await findChannelByName(guildId, (c) => c.name.includes('challenges'));
  const feedbackCh = await findChannelByName(guildId, (c) => c.name.includes('feedback'));

  const infoRef = infoCh ? `<#${infoCh.id}>` : 'the info channel';
  const genRef = generalCh ? `<#${generalCh.id}>` : 'the general channel';
  const chalRef = challengesCh ? `<#${challengesCh.id}>` : 'the challenges channel';
  const feedRef = feedbackCh ? `<#${feedbackCh.id}>` : 'the feedback channel';

  await clearChannelMessages(rulesCh.id);

  const embeds = [
    {
      color: config.colors.emerald,
      author: { name: 'CRYPTOX • COMMUNITY GUIDELINES' },
      title: '📜 Server Rules & Code of Conduct',
      description:
        '> **Learn cleanly. Share responsibly. Protect real secrets.**\n' +
        '> Four simple guidelines to keep CryptoX welcoming, sharp, and safe.\n\n' +
        config.symbols.divider,
      fields: [
        {
          name: '1. Mutual Respect',
          value:
            `> • Welcome beginners and experienced security learners alike in ${genRef}\n` +
            '> • Zero harassment, hate speech, or toxicity in text or voice channels',
          inline: false,
        },
        {
          name: '2. Safe Puzzle & Key Hygiene',
          value:
            `> • Never post real passwords, API keys, tokens, or private files in ${chalRef} or ${feedRef}\n` +
            '> • Use synthetic sample text and images when sharing cipher or stego puzzles',
          inline: false,
        },
        {
          name: '3. Educational & Legal Use Only',
          value:
            '> • Classical ciphers and steganography here are strictly for learning, puzzles, and personal projects\n' +
            '> • Do not share malware, stolen data, or instructions for unauthorized access',
          inline: false,
        },
        {
          name: '4. No Spam or Scams',
          value:
            `> • Check official links and feature details in ${infoRef} before asking FAQs\n` +
            '> • Unsolicited invite links, scam links, or DM spam result in an instant ban',
          inline: false,
        },
      ],
      footer: { text: 'CryptoX Protocol • Enforced by Founder & Staff' },
      timestamp: new Date().toISOString(),
    },
  ];

  await discordApi('POST', `/channels/${rulesCh.id}/messages`, { embeds });
  console.log(`✓ Posted rules embed to #${rulesCh.name} (${rulesCh.id})`);
}

main().catch((err) => {
  console.error(err.message);
  process.exit(1);
});
