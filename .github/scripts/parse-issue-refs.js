#!/usr/bin/env node
/**
 * Parse GitHub issue numbers from a branch name and PR title/body.
 * Used by ticket lifecycle workflows.
 *
 * Usage:
 *   node parse-issue-refs.js --branch feature/2-foo --title "..." --body "..."
 *   node parse-issue-refs.js --self-test
 *
 * Outputs JSON array of unique positive integers to stdout.
 */

const BRANCH_PATTERN = /^feature\/(\d+)(?:-|$)/i;
const TEXT_PATTERN = /(?:fixes|closes|resolves|ticket)\s*:?\s*#(\d+)/gi;

function parseIssueRefs({ branch = '', title = '', body = '', pullNumber = null }) {
  const refs = new Set();

  const branchMatch = branch.match(BRANCH_PATTERN);
  if (branchMatch) {
    refs.add(Number(branchMatch[1]));
  }

  const text = `${title}\n${body}`;
  for (const match of text.matchAll(TEXT_PATTERN)) {
    refs.add(Number(match[1]));
  }

  if (pullNumber !== null && pullNumber !== undefined) {
    refs.delete(Number(pullNumber));
  }

  return [...refs].filter((n) => Number.isInteger(n) && n > 0).sort((a, b) => a - b);
}

function parseArgs(argv) {
  const options = {
    branch: '',
    title: '',
    body: '',
    pullNumber: null,
    selfTest: false,
  };

  for (let i = 2; i < argv.length; i++) {
    const arg = argv[i];
    if (arg === '--self-test') {
      options.selfTest = true;
    } else if (arg === '--branch' && argv[i + 1]) {
      options.branch = argv[++i];
    } else if (arg === '--title' && argv[i + 1]) {
      options.title = argv[++i];
    } else if (arg === '--body' && argv[i + 1]) {
      options.body = argv[++i];
    } else if (arg === '--pull-number' && argv[i + 1]) {
      options.pullNumber = Number(argv[++i]);
    }
  }

  return options;
}

function runSelfTest() {
  const cases = [
    {
      name: 'branch only',
      input: { branch: 'feature/3-reorder-items' },
      expected: [3],
    },
    {
      name: 'ticket legacy',
      input: { branch: '', body: 'ticket: #1\n\nSome notes' },
      expected: [1],
    },
    {
      name: 'fixes keyword',
      input: { branch: 'cursor/foo-0993', body: 'Fixes #2' },
      expected: [2],
    },
    {
      name: 'branch and body union',
      input: { branch: 'feature/4-stores', body: 'Also relates to #5' },
      expected: [4],
    },
    {
      name: 'exclude pull number collision',
      input: {
        branch: 'feature/9-android-list',
        body: 'Fixes #9',
        pullNumber: 9,
      },
      expected: [],
    },
    {
      name: 'closes case insensitive',
      input: { body: 'CLOSES: #7' },
      expected: [7],
    },
  ];

  let failed = 0;
  for (const { name, input, expected } of cases) {
    const actual = parseIssueRefs(input);
    const ok =
      actual.length === expected.length && actual.every((v, i) => v === expected[i]);
    if (!ok) {
      failed++;
      console.error(`FAIL ${name}: expected ${JSON.stringify(expected)}, got ${JSON.stringify(actual)}`);
    }
  }

  if (failed > 0) {
    process.exit(1);
  }
  console.log(`All ${cases.length} self-tests passed.`);
}

function main() {
  const options = parseArgs(process.argv);
  if (options.selfTest) {
    runSelfTest();
    return;
  }

  const refs = parseIssueRefs(options);
  process.stdout.write(JSON.stringify(refs));
}

main();