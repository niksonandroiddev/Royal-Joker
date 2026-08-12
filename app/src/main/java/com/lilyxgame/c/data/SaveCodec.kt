package com.lilyxgame.c.data

import com.lilyxgame.c.domain.AchievementId
import com.lilyxgame.c.domain.BoosterInventory
import com.lilyxgame.c.domain.BoosterType
import com.lilyxgame.c.domain.ChallengeKind
import com.lilyxgame.c.domain.CollectionState
import com.lilyxgame.c.domain.DailyChallenge
import com.lilyxgame.c.domain.DailyChallengeState
import com.lilyxgame.c.domain.DailyGiftState
import com.lilyxgame.c.domain.GameSettings
import com.lilyxgame.c.domain.JewelStats
import com.lilyxgame.c.domain.LevelResult
import com.lilyxgame.c.domain.LifetimeStats
import com.lilyxgame.c.domain.MilestoneId
import com.lilyxgame.c.domain.ProgressState
import com.lilyxgame.c.game.model.JewelColor
import org.json.JSONArray
import org.json.JSONObject

/**
 * Hand-rolled JSON persistence over org.json (present on Android and in JVM tests).
 * Decoding is defensive: any malformed section falls back to its default so a
 * corrupted save never crashes the game or wipes unrelated progress.
 */
object SaveCodec {

    fun encode(save: SaveData): String {
        val root = JSONObject()

        root.put("progress", JSONObject().apply {
            for ((id, result) in save.progress.results) {
                put(id.toString(), JSONObject().put("s", result.stars).put("b", result.bestScore))
            }
        })
        root.put("xp", save.xp)
        root.put("grantedRanks", JSONArray(save.grantedRanks.toList()))
        root.put("frames", JSONArray(save.unlockedFrames.toList()))
        root.put("selectedFrame", save.selectedFrame)

        root.put("boosters", JSONObject().apply {
            for ((type, count) in save.boosters.counts) put(type.name, count)
        })

        root.put("collection", JSONObject().apply {
            put("bonus", save.collection.bonusPoints)
            put("jewels", JSONObject().apply {
                for ((color, stats) in save.collection.stats) {
                    put(color.name, JSONObject().apply {
                        put("d", stats.discovered)
                        put("c", stats.collected)
                        put("bc", stats.bestChain)
                    })
                }
            })
        })

        root.put("achievements", JSONArray(save.unlockedAchievements.map { it.name }))

        root.put("stats", JSONObject().apply {
            val s = save.stats
            put("gp", s.gamesPlayed); put("v", s.victories); put("pl", s.perfectLevels)
            put("tj", s.totalJewels); put("lc", s.longestChain)
            put("hs", s.highestLevelScore); put("bm", s.bestSingleMoveScore)
            put("lo", s.locksOpened); put("cb", s.chainsBroken); put("tb", s.tilesBroken)
            put("eo", s.envelopesOpened); put("cd", s.chestsDelivered)
            put("bc", s.bombsCreated); put("cc", s.crownsCreated)
            put("wc", s.wildsCreated); put("pc", s.prismsCreated)
            put("sc", s.specialCombos); put("ct", s.cascadesTotal); put("bcc", s.bestCascadeChain)
            put("st", s.showtimes); put("lp", s.loopsClosed); put("gc", s.giftsClaimed)
            put("dc", s.dailyChallengesCompleted); put("bu", s.boostersUsed)
            put("bw", s.bestWinStreak)
        })

        root.put("daily", JSONObject().apply {
            put("day", save.dailyChallenges.epochDay)
            put("challenges", JSONArray().apply {
                for (c in save.dailyChallenges.challenges) {
                    put(JSONObject().apply {
                        put("k", c.kind.name); put("p", c.param); put("t", c.target)
                        put("pr", c.progress); put("cl", c.claimed)
                    })
                }
            })
        })

        root.put("gift", JSONObject().apply {
            put("last", save.dailyGift.lastClaimEpochDay)
            put("idx", save.dailyGift.streakIndex)
            put("total", save.dailyGift.totalClaims)
        })

        root.put("winStreak", save.winStreak)
        root.put("milestones", JSONArray(save.claimedMilestones.map { it.name }))
        root.put("starChests", JSONArray(save.claimedStarChests.toList()))

        root.put("settings", JSONObject().apply {
            put("music", save.settings.musicEnabled)
            put("sound", save.settings.soundEnabled)
            put("haptics", save.settings.hapticsEnabled)
            put("boosterIntros", JSONArray(save.settings.seenBoosterIntros.map { it.name }))
            put("howto", save.settings.seenHowToPlay)
        })

        return root.toString()
    }

    fun decode(raw: String?): SaveData {
        if (raw.isNullOrBlank()) return SaveData()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return SaveData()
        val defaults = SaveData()

        val progress = section(defaults.progress) {
            val obj = root.getJSONObject("progress")
            val results = mutableMapOf<Int, LevelResult>()
            for (key in obj.keys()) {
                val id = key.toIntOrNull() ?: continue
                val entry = obj.optJSONObject(key) ?: continue
                results[id] = LevelResult(entry.optInt("s", 0), entry.optInt("b", 0))
            }
            ProgressState(results)
        }

        val boosters = section(defaults.boosters) {
            val obj = root.getJSONObject("boosters")
            val counts = mutableMapOf<BoosterType, Int>()
            for (key in obj.keys()) {
                val type = enumOrNull<BoosterType>(key) ?: continue
                counts[type] = obj.optInt(key, 0).coerceAtLeast(0)
            }
            BoosterInventory(counts)
        }

        val collection = section(defaults.collection) {
            val obj = root.getJSONObject("collection")
            val jewels = obj.optJSONObject("jewels") ?: JSONObject()
            val stats = mutableMapOf<JewelColor, JewelStats>()
            for (key in jewels.keys()) {
                val color = enumOrNull<JewelColor>(key) ?: continue
                val entry = jewels.optJSONObject(key) ?: continue
                stats[color] = JewelStats(
                    discovered = entry.optBoolean("d", false),
                    collected = entry.optInt("c", 0),
                    bestChain = entry.optInt("bc", 0)
                )
            }
            CollectionState(stats, obj.optInt("bonus", 0))
        }

        val achievements = section(defaults.unlockedAchievements) {
            enumSet<AchievementId>(root.getJSONArray("achievements"))
        }

        val stats = section(defaults.stats) {
            val s = root.getJSONObject("stats")
            LifetimeStats(
                gamesPlayed = s.optInt("gp"), victories = s.optInt("v"),
                perfectLevels = s.optInt("pl"), totalJewels = s.optInt("tj"),
                longestChain = s.optInt("lc"), highestLevelScore = s.optInt("hs"),
                bestSingleMoveScore = s.optInt("bm"), locksOpened = s.optInt("lo"),
                chainsBroken = s.optInt("cb"), tilesBroken = s.optInt("tb"),
                envelopesOpened = s.optInt("eo"), chestsDelivered = s.optInt("cd"),
                bombsCreated = s.optInt("bc"), crownsCreated = s.optInt("cc"),
                wildsCreated = s.optInt("wc"), prismsCreated = s.optInt("pc"),
                specialCombos = s.optInt("sc"), cascadesTotal = s.optInt("ct"),
                bestCascadeChain = s.optInt("bcc"), showtimes = s.optInt("st"),
                loopsClosed = s.optInt("lp"), giftsClaimed = s.optInt("gc"),
                dailyChallengesCompleted = s.optInt("dc"), boostersUsed = s.optInt("bu"),
                bestWinStreak = s.optInt("bw")
            )
        }

        val daily = section(defaults.dailyChallenges) {
            val obj = root.getJSONObject("daily")
            val list = mutableListOf<DailyChallenge>()
            val arr = obj.optJSONArray("challenges") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val entry = arr.optJSONObject(i) ?: continue
                val kind = enumOrNull<ChallengeKind>(entry.optString("k")) ?: continue
                list += DailyChallenge(
                    kind = kind,
                    param = entry.optInt("p"),
                    target = entry.optInt("t").coerceAtLeast(1),
                    progress = entry.optInt("pr"),
                    claimed = entry.optBoolean("cl", false)
                )
            }
            DailyChallengeState(obj.optLong("day", -1), list)
        }

        val gift = section(defaults.dailyGift) {
            val obj = root.getJSONObject("gift")
            DailyGiftState(
                lastClaimEpochDay = obj.optLong("last", -1),
                streakIndex = obj.optInt("idx", 0).coerceIn(0, 6),
                totalClaims = obj.optInt("total", 0)
            )
        }

        val settings = section(defaults.settings) {
            val obj = root.getJSONObject("settings")
            GameSettings(
                musicEnabled = obj.optBoolean("music", true),
                soundEnabled = obj.optBoolean("sound", true),
                hapticsEnabled = obj.optBoolean("haptics", true),
                seenBoosterIntros = enumSet<BoosterType>(
                    obj.optJSONArray("boosterIntros") ?: JSONArray()
                ),
                seenHowToPlay = obj.optBoolean("howto", false)
            )
        }

        return SaveData(
            progress = progress,
            xp = root.optInt("xp", 0).coerceAtLeast(0),
            grantedRanks = section(defaults.grantedRanks) {
                intSet(root.getJSONArray("grantedRanks"))
            },
            unlockedFrames = section(defaults.unlockedFrames) {
                stringSet(root.getJSONArray("frames")).ifEmpty { defaults.unlockedFrames }
            },
            selectedFrame = root.optString("selectedFrame", defaults.selectedFrame),
            boosters = boosters,
            collection = collection,
            unlockedAchievements = achievements,
            stats = stats,
            dailyChallenges = daily,
            dailyGift = gift,
            winStreak = root.optInt("winStreak", 0).coerceAtLeast(0),
            claimedMilestones = section(defaults.claimedMilestones) {
                enumSet<MilestoneId>(root.getJSONArray("milestones"))
            },
            claimedStarChests = section(defaults.claimedStarChests) {
                intSet(root.getJSONArray("starChests"))
            },
            settings = settings
        )
    }

    private inline fun <T> section(default: T, block: () -> T): T =
        runCatching(block).getOrDefault(default)

    private inline fun <reified E : Enum<E>> enumOrNull(name: String?): E? =
        enumValues<E>().firstOrNull { it.name == name }

    private inline fun <reified E : Enum<E>> enumSet(arr: JSONArray): Set<E> = buildSet {
        for (i in 0 until arr.length()) enumOrNull<E>(arr.optString(i))?.let { add(it) }
    }

    private fun intSet(arr: JSONArray): Set<Int> = buildSet {
        for (i in 0 until arr.length()) add(arr.optInt(i))
    }

    private fun stringSet(arr: JSONArray): Set<String> = buildSet {
        for (i in 0 until arr.length()) arr.optString(i)?.takeIf { it.isNotBlank() }?.let { add(it) }
    }
}
