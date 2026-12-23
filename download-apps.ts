import { mkdir, readFile, writeFile } from "node:fs/promises";
import { existsSync } from "node:fs";
import { dirname, join } from "node:path";

const BASE_URL = "https://bottleship.happydog.games/apps";
const TARGET_DIR = "./public"; // Saves directly into public/apps/...

// 1. Collect all URLs from games-catalog.json and deployment.json
const catalogRaw = await readFile("public/games-catalog.json", "utf-8");
const deploymentRaw = await readFile("public/deployment.json", "utf-8");

const catalog = JSON.parse(catalogRaw);
const deployment = JSON.parse(deploymentRaw);

const urls = new Set<string>();

// Add all wgbUrl entries from the catalog
for (const item of catalog) {
  if (item.wgbUrl) urls.add(item.wgbUrl);
}

// Add soundfonts from deployment.json
const deployMatches = deploymentRaw.matchAll(/["'](\/apps\/[^"']+)["']/g);
for (const match of deployMatches) {
  urls.add(match[1]);
}

console.log(`Files found to download: ${urls.size}`);

// 2. Download sequentially
for (const rawUrl of urls) {
  // Strip query parameters like ?rev=20261005 for the local file path
  const cleanPath = rawUrl.split("?")[0];
  const destPath = join(TARGET_DIR, cleanPath);

  if (existsSync(destPath)) {
    console.log(`[Skipped] Already downloaded: ${cleanPath}`);
    continue;
  }

  const fullUrl = `${BASE_URL}${rawUrl}`;
  console.log(`[Downloading] ${fullUrl} ...`);

  try {
    const res = await fetch(fullUrl);
    if (!res.ok) {
      console.error(`[Error ${res.status}] Failed to download ${rawUrl}`);
      continue;
    }

    const buffer = await res.arrayBuffer();
    await mkdir(dirname(destPath), { recursive: true });
    await writeFile(destPath, new Uint8Array(buffer));
    console.log(`[Done] Saved to ${destPath} (${(buffer.byteLength / 1024 / 1024).toFixed(1)} MB)`);
  } catch (err) {
    console.error(`[Network failure] ${rawUrl}:`, err);
  }
}
