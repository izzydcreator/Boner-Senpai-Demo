package com.example.engine

import com.example.data.ExtensionFileAsset
import org.json.JSONArray
import org.json.JSONObject

object ExtensionAssets {

    fun buildBundle(domains: List<String>): List<ExtensionFileAsset> {
        val safeDomains = domains.ifEmpty { listOf("example-adult-site.com") }
        val jsonDomains = JSONArray(safeDomains).toString(2)

        val manifest = """
            {
              "manifest_version": 3,
              "name": "Boner Senpai Bridge (Local Only)",
              "version": "1.0.0",
              "description": "Logs only domain, start timestamp, and duration for your configured list. Zero page content, zero keystrokes, zero media.",
              "permissions": ["tabs", "storage", "alarms"],
              "background": {
                "service_worker": "background.js"
              },
              "action": {
                "default_popup": "popup.html",
                "default_title": "Boner Senpai Bridge"
              }
            }
        """.trimIndent()

        val backgroundJs = """
            const DEFAULT_DOMAINS = $jsonDomains;

            let active = { domain: null, startedAt: null };

            function normalizeHost(url) {
              try { return new URL(url).hostname.replace(/^www\./, '').toLowerCase(); }
              catch { return null; }
            }

            async function getDomains() {
              const res = await chrome.storage.local.get({ domains: DEFAULT_DOMAINS });
              return res.domains;
            }

            async function flushActive() {
              if (!active.domain || !active.startedAt) return;
              const now = Date.now();
              const durationSeconds = Math.round((now - active.startedAt) / 1000);
              const finished = { domain: active.domain, startedAt: active.startedAt, durationSeconds };
              active = { domain: null, startedAt: null };
              if (durationSeconds < 15) return;
              const { logs = [] } = await chrome.storage.local.get({ logs: [] });
              logs.push(finished);
              await chrome.storage.local.set({ logs });
            }

            async function handleTabChange(url) {
              const host = normalizeHost(url);
              const domains = await getDomains();
              const match = host && domains.find(d => host === d || host.endsWith('.' + d));
              if (match === active.domain) return;
              await flushActive();
              if (match) {
                active = { domain: match, startedAt: Date.now() };
              }
            }

            chrome.tabs.onActivated.addListener(async ({ tabId }) => {
              const tab = await chrome.tabs.get(tabId);
              if (tab && tab.url) handleTabChange(tab.url);
            });

            chrome.tabs.onUpdated.addListener((tabId, changeInfo, tab) => {
              if (tab.active && changeInfo.url) handleTabChange(changeInfo.url);
            });

            chrome.alarms.create('senpai-heartbeat', { periodInMinutes: 1 });
            chrome.alarms.onAlarm.addListener((alarm) => {
              if (alarm.name === 'senpai-heartbeat') flushActive();
            });
        """.trimIndent()

        val popupHtml = """
            <!doctype html>
            <html>
              <body style="background:#0D0C14;color:#F6F4FF;font-family:sans-serif;width:240px;padding:12px;">
                <h3 style="margin:0 0 6px;color:#B6FF3B;">Boner Senpai Bridge</h3>
                <p style="font-size:12px;color:#B7B2CE;">Local-only. Records domain + duration + timestamp only.</p>
                <div id="count" style="margin:8px 0;font-weight:bold;">Loading...</div>
                <button id="export" style="width:100%;padding:8px;background:#B6FF3B;color:#0D0C14;border:none;border-radius:8px;font-weight:bold;">Copy Export JSON</button>
                <button id="clear" style="width:100%;margin-top:6px;padding:6px;background:#25213B;color:#FF4D8D;border:none;border-radius:8px;">Clear Local Logs</button>
                <script src="popup.js"></script>
              </body>
            </html>
        """.trimIndent()

        val popupJs = """
            async function refresh() {
              const { logs = [] } = await chrome.storage.local.get({ logs: [] });
              document.getElementById('count').textContent = logs.length + ' session(s) queued';
              return logs;
            }
            document.getElementById('export').onclick = async () => {
              const logs = await refresh();
              const payload = JSON.stringify({ schema: 'boner-senpai-v1', sessions: logs }, null, 2);
              await navigator.clipboard.writeText(payload);
              document.getElementById('export').textContent = 'Copied! Paste in App';
            };
            document.getElementById('clear').onclick = async () => {
              await chrome.storage.local.set({ logs: [] });
              refresh();
            };
            refresh();
        """.trimIndent()

        return listOf(
            ExtensionFileAsset("manifest.json", "Manifest V3", manifest),
            ExtensionFileAsset("background.js", "Service Worker", backgroundJs),
            ExtensionFileAsset("popup.html", "Popup UI", popupHtml),
            ExtensionFileAsset("popup.js", "Export Script", popupJs),
        )
    }

    data class ImportedExtensionSession(
        val domain: String,
        val startTimeMs: Long,
        val durationMinutes: Int,
    )

    fun parseImportJson(raw: String): Result<List<ImportedExtensionSession>> {
        return runCatching {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) { "Paste or select a JSON log first." }
            val array = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val obj = JSONObject(trimmed)
                when {
                    obj.has("sessions") -> obj.getJSONArray("sessions")
                    obj.has("logs") -> obj.getJSONArray("logs")
                    obj.has("domain") -> JSONArray().put(obj)
                    else -> throw IllegalArgumentException("Missing 'sessions' array or 'domain' field.")
                }
            }
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val domain = item.optString("domain", "")
                        .trim()
                        .removePrefix("https://")
                        .removePrefix("http://")
                        .removePrefix("www.")
                        .substringBefore("/")
                        .lowercase()
                    if (domain.isBlank()) continue
                    val startedAt = item.optLong("startedAt", item.optLong("timestamp", System.currentTimeMillis()))
                    val durationSec = when {
                        item.has("durationSeconds") -> item.optInt("durationSeconds", 60)
                        item.has("durationMinutes") -> item.optInt("durationMinutes", 1) * 60
                        item.has("duration") -> item.optInt("duration", 60)
                        else -> 600
                    }
                    val minutes = ((durationSec + 59) / 60).coerceIn(1, 240)
                    add(ImportedExtensionSession(domain = domain, startTimeMs = startedAt, durationMinutes = minutes))
                }
            }.also {
                require(it.isNotEmpty()) { "No valid domain sessions found in that JSON." }
            }
        }
    }

    fun buildSamplePayload(domains: List<String>): String {
        val sampleDomain = domains.firstOrNull() ?: "pornhub.com"
        val now = System.currentTimeMillis()
        val obj = JSONObject().apply {
            put("schema", "boner-senpai-v1")
            put("sessions", JSONArray().apply {
                put(JSONObject().apply {
                    put("domain", sampleDomain)
                    put("startedAt", now - 1000L * 60 * 90)
                    put("durationSeconds", 780)
                })
            })
        }
        return obj.toString(2)
    }
}
