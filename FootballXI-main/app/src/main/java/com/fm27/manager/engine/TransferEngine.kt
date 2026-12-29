package com.fm27.manager.engine

import com.fm27.manager.data.*
import kotlin.math.roundToInt
import kotlin.random.Random

object TransferEngine {

    fun attemptBuyPlayer(
        save: CareerSave,
        playerId: String,
        bidAmountM: Double
    ): Pair<CareerSave, String> {
        val buyer = save.userClub ?: return save to "Klub tidak ditemukan."
        val player = save.players.find { it.id == playerId } ?: return save to "Pemain tidak ditemukan."
        if (player.clubId == buyer.id) return save to "Pemain sudah ada di skuadmu."
        if (bidAmountM > buyer.transferBudgetM) {
            return save to "Anggaran transfer tidak cukup (€${"%.1f".format(buyer.transferBudgetM)}M)."
        }

        val isFreeAgent = player.clubId == null
        val requiredFee = if (isFreeAgent) 0.0 else player.marketValueM * if (player.isTransferListed) 0.85 else 1.05
        if (!isFreeAgent && bidAmountM < requiredFee) {
            return save to "Tawaran €${"%.1f".format(bidAmountM)}M ditolak! Klub meminta minimal €${"%.1f".format(requiredFee)}M."
        }

        val sellerClub = save.clubs.find { it.id == player.clubId }
        val updatedPlayers = save.players.map {
            if (it.id == player.id) {
                it.copy(
                    clubId = buyer.id,
                    contractYears = 4,
                    isTransferListed = false,
                    isScouted = true,
                    morale = 88
                )
            } else it
        }

        val updatedClubs = save.clubs.map { c ->
            when (c.id) {
                buyer.id -> c.copy(
                    transferBudgetM = (c.transferBudgetM - bidAmountM).coerceAtLeast(0.0),
                    balanceM = (c.balanceM - bidAmountM).coerceAtLeast(0.0)
                )
                sellerClub?.id -> c.copy(
                    transferBudgetM = c.transferBudgetM + bidAmountM * 0.75,
                    balanceM = c.balanceM + bidAmountM
                )
                else -> c
            }
        }

        val record = TransferRecord(
            id = "tr_${System.currentTimeMillis()}",
            seasonLabel = save.seasonLabel,
            week = save.currentWeek,
            playerName = player.name,
            fromClub = sellerClub?.name ?: "Free Agent",
            toClub = buyer.name,
            feeM = bidAmountM
        )

        var newRecords = save.allTimeRecords
        if (bidAmountM > newRecords.biggestTransferM) {
            newRecords = newRecords.copy(
                biggestTransferM = bidAmountM,
                biggestTransferPlayer = "${player.name} (${buyer.shortName})",
                biggestTransferSeason = save.seasonLabel
            )
        }

        val msg = if (isFreeAgent) {
            "RESMI! ${player.name} bergabung secara GRATIS ke ${buyer.name}!"
        } else {
            "RESMI! ${player.name} pindah dari ${sellerClub?.name} ke ${buyer.name} (€${"%.1f".format(bidAmountM)}M)."
        }

        val newsItem = NewsItem(
            id = "news_tr_${System.currentTimeMillis()}",
            week = save.currentWeek,
            seasonLabel = save.seasonLabel,
            title = if (isFreeAgent) "Transfer Gratis: ${player.name}" else "Transfer Resmi: ${player.name}",
            body = msg,
            category = "TRANSFER"
        )

        val ledger = FinanceEntry(
            week = save.currentWeek,
            seasonLabel = save.seasonLabel,
            description = "Transfer masuk: ${player.name}",
            amountM = -bidAmountM
        )

        return save.copy(
            clubs = updatedClubs,
            players = updatedPlayers,
            transferHistory = listOf(record) + save.transferHistory,
            allTimeRecords = newRecords,
            news = (listOf(newsItem) + save.news).take(50),
            financeLedger = (listOf(ledger) + save.financeLedger).take(40)
        ) to msg
    }

    fun sellPlayer(save: CareerSave, playerId: String): Pair<CareerSave, String> {
        val seller = save.userClub ?: return save to "Klub tidak ditemukan."
        val player = save.players.find { it.id == playerId && it.clubId == seller.id }
            ?: return save to "Pemain tidak ditemukan di skuadmu."
        val squadSize = save.players.count { it.clubId == seller.id }
        if (squadSize <= 13) return save to "Skuad minimal 13 pemain! Tidak bisa menjual lagi."

        val buyer = save.clubs.filter { it.id != seller.id }.randomOrNull()
        val salePrice = ((player.marketValueM * Random.nextDouble(0.88, 1.15)) * 10).roundToInt() / 10.0

        val updatedPlayers = save.players.map {
            if (it.id == player.id) {
                it.copy(
                    clubId = buyer?.id,
                    isTransferListed = false,
                    contractYears = 3
                )
            } else it
        }
        val updatedClubs = save.clubs.map { c ->
            when (c.id) {
                seller.id -> c.copy(
                    transferBudgetM = c.transferBudgetM + salePrice,
                    balanceM = c.balanceM + salePrice,
                    tactic = c.tactic.copy(startingIds = c.tactic.startingIds.filter { it != player.id })
                )
                else -> c
            }
        }

        val record = TransferRecord(
            id = "tr_${System.currentTimeMillis()}",
            seasonLabel = save.seasonLabel,
            week = save.currentWeek,
            playerName = player.name,
            fromClub = seller.name,
            toClub = buyer?.name ?: "Klub Luar",
            feeM = salePrice
        )

        var newRecords = save.allTimeRecords
        if (salePrice > newRecords.biggestTransferM) {
            newRecords = newRecords.copy(
                biggestTransferM = salePrice,
                biggestTransferPlayer = "${player.name} (${buyer?.shortName ?: "OUT"})",
                biggestTransferSeason = save.seasonLabel
            )
        }

        val msg = "${player.name} terjual ke ${buyer?.name ?: "klub lain"} seharga €${"%.1f".format(salePrice)}M!"
        val newsItem = NewsItem(
            id = "news_sell_${System.currentTimeMillis()}",
            week = save.currentWeek,
            seasonLabel = save.seasonLabel,
            title = "Pemain Terjual: ${player.name}",
            body = msg,
            category = "TRANSFER"
        )
        val ledger = FinanceEntry(
            week = save.currentWeek,
            seasonLabel = save.seasonLabel,
            description = "Transfer keluar: ${player.name}",
            amountM = salePrice
        )

        return save.copy(
            clubs = updatedClubs,
            players = updatedPlayers,
            transferHistory = listOf(record) + save.transferHistory,
            allTimeRecords = newRecords,
            news = (listOf(newsItem) + save.news).take(50),
            financeLedger = (listOf(ledger) + save.financeLedger).take(40)
        ) to msg
    }

    fun renewContract(save: CareerSave, playerId: String, years: Int = 3): Pair<CareerSave, String> {
        val club = save.userClub ?: return save to "Klub tidak ditemukan."
        val player = save.players.find { it.id == playerId && it.clubId == club.id }
            ?: return save to "Pemain tidak ditemukan."
        val newWage = (player.wageK * 1.15).roundToInt()
        val updatedPlayers = save.players.map {
            if (it.id == playerId) {
                it.copy(contractYears = years, wageK = newWage, morale = (it.morale + 10).coerceAtMost(100))
            } else it
        }
        return save.copy(players = updatedPlayers) to "Kontrak ${player.name} diperpanjang $years tahun (€${newWage}K/mgg)."
    }

    fun scoutPlayer(save: CareerSave, playerId: String): Pair<CareerSave, String> {
        val player = save.players.find { it.id == playerId } ?: return save to "Pemain tidak ditemukan."
        val updated = save.players.map { if (it.id == playerId) it.copy(isScouted = true) else it }
        val report = "Laporan Scout: ${player.name} — OVR ${player.overall} / POT ${player.potential} (${player.position}, €${"%.1f".format(player.marketValueM)}M)"
        return save.copy(players = updated) to report
    }
}
