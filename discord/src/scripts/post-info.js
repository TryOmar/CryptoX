import { config } from '../config.js';
import {
  clearChannelMessages,
  discordApi,
  findChannelByName,
  getCredentials,
} from '../utils/discordRest.js';

async function main() {
  const { guildId } = getCredentials();
  const infoCh = await findChannelByName(guildId, (c) => c.name.includes('info'));
  if (!infoCh) throw new Error('Could not find #💎・info channel');

  const feedbackCh = await findChannelByName(guildId, (c) => c.name.includes('feedback'));
  const challengesCh = await findChannelByName(guildId, (c) => c.name.includes('challenges'));
  const announcementsCh = await findChannelByName(guildId, (c) => c.name.includes('announcements'));

  const feedbackRef = feedbackCh ? `<#${feedbackCh.id}>` : 'the feedback channel';
  const challengesRef = challengesCh ? `<#${challengesCh.id}>` : 'the challenges channel';
  const announcementsRef = announcementsCh ? `<#${announcementsCh.id}>` : 'the announcements channel';

  await clearChannelMessages(infoCh.id);

  // Modular 4-card architecture: Hero, Features, Official Links & Privacy, Get Involved & Support
  // Strict 2-line Key/Value format, zero cramped 3-column inline blocks, zero em dashes
  const embeds = [
    {
      color: config.colors.emerald,
      author: { name: 'CRYPTOX • OFFICIAL COMMUNITY' },
      title: '💎 CryptoX: Classical Cryptography & Steganography',
      description:
        '> **Classical cryptography and steganography, right on your phone.**\n' +
        '> Free, ad-free, offline-first Android toolkit for learning ciphers, hiding data in images, and testing your security knowledge.',
    },
    {
      color: config.colors.obsidian,
      title: '⚡ Core App Features',
      description:
        '**Substitution & Transposition Ciphers**\n' +
        '8 substitution ciphers (including mod 26 One-Time Pad, Binary OTP, Hill 2x2, and DES) plus 3 transposition ciphers.\n\n' +
        '**LSB Image Steganography**\n' +
        'Hide text or files inside PNG images with optional DES encryption using Android zero-permission system picker.\n\n' +
        '**Secure Random Generators**\n' +
        'Password, number, name, and text generators powered by `SecureRandom`.\n\n' +
        '**Trivia & History Quiz**\n' +
        '210 cryptography facts and multiple-choice questions built right into the app.',
    },
    {
      color: config.colors.blue,
      title: '🔗 Official Links & Privacy',
      description:
        '**Website & Live Browser Demos**\n' +
        `[cryptox-x.vercel.app](${config.brand.links.website})\n\n` +
        '**Google Play Store**\n' +
        `[Download CryptoX for Android](${config.brand.links.playStore})\n\n` +
        '**Privacy Policy**\n' +
        `[cryptox-x.vercel.app/privacy](${config.brand.links.privacy})\n\n` +
        '**GitHub Repository (Public)**\n' +
        `[github.com/TryOmar/CryptoX](${config.brand.links.github})`,
    },
    {
      color: config.colors.purple,
      title: '🤝 Open Source, Community & Support',
      description:
        'CryptoX is free, ad-free, and offline-first: no accounts, no analytics, and zero tracking database.\n\n' +
        '> **Quick Actions**\n' +
        `> • Check new Play Store releases in ${announcementsRef}\n` +
        `> • Try cipher and steganography puzzles in ${challengesRef}\n` +
        `> • Report bugs or align on scope before large PRs in ${feedbackRef}\n` +
        `> • Support maintenance on [Buy Me a Coffee](${config.brand.links.donate}) (Supporter role and website wall are added manually)`,
      footer: { text: 'CryptoX v1.2.0 • Kotlin • Material 3 • Offline-First' },
      timestamp: new Date().toISOString(),
    },
  ];

  const components = [
    {
      type: 1,
      components: [
        { type: 2, style: 5, label: 'Google Play', url: config.brand.links.playStore },
        { type: 2, style: 5, label: 'Website & Demos', url: config.brand.links.website },
        { type: 2, style: 5, label: 'Privacy Policy', url: config.brand.links.privacy },
        { type: 2, style: 5, label: 'GitHub', url: config.brand.links.github },
        { type: 2, style: 5, label: 'Buy Me a Coffee', url: config.brand.links.donate },
      ],
    },
  ];

  await discordApi('POST', `/channels/${infoCh.id}/messages`, { embeds, components });
  console.log(`✓ Posted 4-card info suite to #${infoCh.name} (${infoCh.id})`);
}

main().catch((err) => {
  console.error(err.message);
  process.exit(1);
});
