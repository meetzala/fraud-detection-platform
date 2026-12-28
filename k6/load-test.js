import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Rate } from 'k6/metrics';

export const errorRate = new Rate('errors');
export const latency = new Counter('latency');

// k6/load-test.js — reduced version
export const options = {
  stages: [
    { duration: '30s', target: 20 },
    { duration: '1m', target: 20 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<2000'],
    http_req_failed: ['rate<0.1'],
  },
};

const API_BASE = __ENV.API_BASE || 'http://localhost:8080';

const transactions = [
  { transaction_id: "TXN-LOAD-001", account_id: "ACC-001", amount: 150.00, merchant_id: "MERCH-A", location: "US" },
  { transaction_id: "TXN-LOAD-002", account_id: "ACC-002", amount: 5200.00, merchant_id: "MERCH-B", location: "HIGH_RISK" },
  { transaction_id: "TXN-LOAD-003", account_id: "ACC-003", amount: 89.99, merchant_id: "MERCH-C", location: "US" },
  { transaction_id: "TXN-LOAD-004", account_id: "ACC-004", amount: 3100.00, merchant_id: "MERCH-D", location: "EU" },
  { transaction_id: "TXN-LOAD-005", account_id: "ACC-005", amount: 12500.00, merchant_id: "MERCH-E", location: "HIGH_RISK" },
];

export default function () {
  const txn = transactions[Math.floor(Math.random() * transactions.length)];
  txn.transaction_id = `TXN-${Date.now()}-${Math.floor(Math.random() * 10000)}`;

  const res = http.post(`${API_BASE}/enrich`, JSON.stringify(txn), {
    headers: { 'Content-Type': 'application/json' },
  });

  check(res, {
    'status is 200': (r) => r.status === 200,
    'response has transactionId': (r) => r.json('transaction_id') !== undefined,
  }) || errorRate.add(1);

  sleep(0.01);
}