// Small CLI around the official @actual-app/api client.
// Called by the Kotlin service: `node actual-cli.mjs <latest|import>`, JSON on stdin,
// a single JSON document on stdout. Everything else (library logs) goes to stderr.
import fs from 'node:fs';
import * as api from '@actual-app/api';

// The client logs with console.log; keep stdout clean for our result.
for (const m of ['log', 'info', 'debug', 'warn']) console[m] = (...a) => console.error(...a);

const env = name => {
  const v = process.env[name];
  if (!v) throw new Error(`Missing environment variable ${name}`);
  return v;
};

const findAccount = async name => {
  const account = (await api.getAccounts()).find(
    a => !a.closed && a.name.toLowerCase().includes(name.toLowerCase()),
  );
  if (!account) throw new Error(`No Actual account found for '${name}'`);
  return account;
};

async function run(op, input) {
  const dataDir = process.env.ACTUAL_DATA_DIR || './actual-data';
  fs.mkdirSync(dataDir, { recursive: true });

  await api.init({
    dataDir,
    serverURL: env('ACTUAL_URL'),
    sessionToken: env('ACTUAL_API_KEY'),
  });
  try {
    await api.downloadBudget(env('ACTUAL_BUDGET_SYNC_ID'));
    const account = await findAccount(input.accountName);

    if (op === 'latest') {
      const txs = await api.getTransactions(account.id, '1970-01-01', '2100-01-01');
      const latestDate = txs.map(t => t.date).sort().pop() ?? null;
      return { accountId: account.id, latestDate };
    }

    if (op === 'import') {
      const transactions = input.transactions.map(t => ({ ...t, account: account.id }));
      const result = await api.importTransactions(account.id, transactions);
      await api.sync();
      return { added: result.added.length, updated: result.updated.length, errors: result.errors ?? [] };
    }

    throw new Error(`Unknown operation '${op}'`);
  } finally {
    await api.shutdown();
  }
}

try {
  const input = JSON.parse(fs.readFileSync(0, 'utf8') || '{}');
  const result = await run(process.argv[2], input);
  process.stdout.write(JSON.stringify(result));
  process.exit(0);
} catch (e) {
  console.error(`actual-cli error: ${e?.message ?? e}`);
  process.exit(1);
}
