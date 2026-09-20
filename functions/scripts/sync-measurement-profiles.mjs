import { copyFile, mkdir } from "node:fs/promises";

const destination = new URL("../src/generated/measurement-profiles-v1.json", import.meta.url);
await mkdir(new URL("../src/generated/", import.meta.url), { recursive: true });
await copyFile(new URL("../../shared/measurement-profiles-v1.json", import.meta.url), destination);
