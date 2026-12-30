package com.chesscoach

object GambitListB {
    fun list(): List<Gambit> = listOf(
        Gambit(26,"Budapest Gambit","black",listOf("d2d4","g8f6","c2c4","e7e5"),"1.d4 Nf6 2.c4 e5","Korban pion e untuk inisiatif."),
        Gambit(27,"Benko Gambit","black",listOf("d2d4","g8f6","c2c4","c7c5","d4d5","b7b5"),"1.d4 Nf6 2.c4 c5 3.d5 b5","Korban pion b untuk tekanan sayap."),
        Gambit(28,"Benko Gambit Accepted","black",listOf("d2d4","g8f6","c2c4","c7c5","d4d5","b7b5","c4b5","a7a6"),"1.d4 Nf6 2.c4 c5 3.d5 b5 4.cxb5 a6","Varian Benko diterima."),
        Gambit(29,"Blumenfeld Gambit","black",listOf("d2d4","g8f6","c2c4","e7e6","g1f3","c7c5","d4d5","b7b5"),"1.d4 Nf6 2.c4 e6 3.Nf3 c5 4.d5 b5","Korban pion b untuk pusat."),
        Gambit(30,"Albin Countergambit","black",listOf("d2d4","d7d5","c2c4","e7e5"),"1.d4 d5 2.c4 e5","Korban pion e untuk serangan."),
        Gambit(31,"Englund Gambit","black",listOf("d2d4","e7e5"),"1.d4 e5","Korban pion e langsung."),
        Gambit(32,"Latvian Gambit","black",listOf("e2e4","e7e5","g1f3","f7f5"),"1.e4 e5 2.Nf3 f5","Korban pion f untuk serangan."),
        Gambit(33,"Elephant Gambit","black",listOf("e2e4","e7e5","g1f3","d7d5"),"1.e4 e5 2.Nf3 d5","Korban pion d untuk tempo."),
        Gambit(34,"Falkbeer Countergambit","black",listOf("e2e4","e7e5","f2f4","d7d5"),"1.e4 e5 2.f4 d5","Melawan King's Gambit dengan d5."),
        Gambit(35,"From's Gambit","black",listOf("f2f4","e7e5"),"1.f4 e5","Melawan Bird Opening."),
        Gambit(36,"Marshall Gambit","black",listOf("e2e4","e7e5","g1f3","b8c6","f1b5","a7a6","b5a4","g8f6","e1g1","f8e7","f1e1","b7b5"),"1.e4 e5 2.Nf3 Nc6 3.Bb5 a6 4.Ba4 Nf6 5.O-O Be7 6.Re1 b5","Marshall Attack terkenal."),
        Gambit(37,"Schliemann Gambit","black",listOf("e2e4","e7e5","g1f3","b8c6","f1b5","f7f5"),"1.e4 e5 2.Nf3 Nc6 3.Bb5 f5","Korban pion f di Ruy Lopez."),
        Gambit(38,"Rousseau Gambit","black",listOf("e2e4","e7e5","g1f3","b8c6","f1c4","f7f5"),"1.e4 e5 2.Nf3 Nc6 3.Bc4 f5","Korban pion f terhadap Italian."),
        Gambit(39,"Stafford Gambit","black",listOf("e2e4","e7e5","g1f3","g8f6","f3e5","b8c6","e5c6","d7c6"),"1.e4 e5 2.Nf3 Nf6 3.Nxe5 Nc6 4.Nxc6 dxc6","Petrov dengan korban pion."),
        Gambit(40,"Traxler Countergambit","black",listOf("e2e4","e7e5","g1f3","b8c6","f1c4","g8f6","f3g5","f8c5"),"1.e4 e5 2.Nf3 Nc6 3.Bc4 Nf6 4.Ng5 Bc5","Korban pion terhadap Two Knights."),
        Gambit(41,"Two Knights Defense","black",listOf("e2e4","e7e5","g1f3","b8c6","f1c4","g8f6"),"1.e4 e5 2.Nf3 Nc6 3.Bc4 Nf6","Membiarkan korban f7."),
        Gambit(42,"Icelandic Gambit","black",listOf("e2e4","d7d5","e4d5","g8f6","c2c4","e7e6"),"1.e4 d5 2.exd5 Nf6 3.c4 e6","Korban pion untuk kompensasi."),
        Gambit(43,"Queen's Gambit Accepted","black",listOf("d2d4","d7d5","c2c4","d5c4"),"1.d4 d5 2.c4 dxc4","Menerima pion c."),
        Gambit(44,"Queen's Gambit Declined","black",listOf("d2d4","d7d5","c2c4","e7e6"),"1.d4 d5 2.c4 e6","Menolak gambit dengan solid."),
        Gambit(45,"Slav Defense Gambit","black",listOf("d2d4","d7d5","c2c4","c7c6"),"1.d4 d5 2.c4 c6","Pertahanan Slav."),
        Gambit(46,"Ponziani Countergambit","black",listOf("e2e4","e7e5","g1f3","b8c6","c2c3","d7d5"),"1.e4 e5 2.Nf3 Nc6 3.c3 d5","Korban pion d."),
        Gambit(47,"Cunningham Gambit","black",listOf("e2e4","e7e5","f2f4","e5f4","g1f3","f8e7"),"1.e4 e5 2.f4 exf4 3.Nf3 Be7","Gambit Cunningham."),
        Gambit(48,"Greco Gambit","black",listOf("e2e4","e7e5","g1f3","f7f5","f1c4","f5e4","f3e5","d7d5"),"1.e4 e5 2.Nf3 f5 3.Bc4 fxe4 4.Nxe5 d5","Varian tajam Latvian."),
        Gambit(49,"Philidor Countergambit","black",listOf("e2e4","e7e5","g1f3","d7d6","d2d4","f7f5"),"1.e4 e5 2.Nf3 d6 3.d4 f5","Korban pion f."),
        Gambit(50,"Blackburne Shilling Gambit","black",listOf("e2e4","e7e5","g1f3","b8c6","f1c4","c6d4"),"1.e4 e5 2.Nf3 Nc6 3.Bc4 Nd4","Perangkap klasik Blackburne.")
    )
}
