package com.chesscoach

object GambitListA {
    fun list(): List<Gambit> = listOf(
        Gambit(1,"King's Gambit","white",listOf("e2e4","e7e5","f2f4"),"1.e4 e5 2.f4","Korban pion f untuk kontrol pusat dan serangan raja."),
        Gambit(2,"Queen's Gambit","white",listOf("d2d4","d7d5","c2c4"),"1.d4 d5 2.c4","Tawarkan pion c untuk menguasai pusat."),
        Gambit(3,"Evans Gambit","white",listOf("e2e4","e7e5","g1f3","b8c6","f1c4","f8c5","b2b4"),"1.e4 e5 2.Nf3 Nc6 3.Bc4 Bc5 4.b4","Korban pion b untuk tempo dan pusat."),
        Gambit(4,"Smith-Morra Gambit","white",listOf("e2e4","c7c5","d2d4","c5d4","c2c3"),"1.e4 c5 2.d4 cxd4 3.c3","Melawan Sicilian dengan korban pion."),
        Gambit(5,"Danish Gambit","white",listOf("e2e4","e7e5","d2d4","e5d4","c2c3"),"1.e4 e5 2.d4 exd4 3.c3","Dua pion untuk serangan cepat."),
        Gambit(6,"Goring Gambit","white",listOf("e2e4","e7e5","g1f3","b8c6","d2d4","e5d4","c2c3"),"1.e4 e5 2.Nf3 Nc6 3.d4 exd4 4.c3","Scotch dengan korban pion c."),
        Gambit(7,"Scotch Gambit","white",listOf("e2e4","e7e5","g1f3","b8c6","d2d4","e5d4","f1c4"),"1.e4 e5 2.Nf3 Nc6 3.d4 exd4 4.Bc4","Aktif dan terbuka."),
        Gambit(8,"Bishop's Gambit","white",listOf("e2e4","e7e5","f2f4","e5f4","f1c4"),"1.e4 e5 2.f4 exf4 3.Bc4","King's Gambit dengan 3.Bc4."),
        Gambit(9,"King's Knight Gambit","white",listOf("e2e4","e7e5","f2f4","e5f4","g1f3"),"1.e4 e5 2.f4 exf4 3.Nf3","King's Gambit klasik 3.Nf3."),
        Gambit(10,"Muzio Gambit","white",listOf("e2e4","e7e5","f2f4","e5f4","g1f3","g7g5","f1c4","g5g4","e1g1","g4f3","d1f3"),"1.e4 e5 2.f4 exf4 3.Nf3 g5 4.Bc4 g4 5.O-O gxf3 6.Qxf3","Kastil dini dan serangan gila."),
        Gambit(11,"Kieseritzky Gambit","white",listOf("e2e4","e7e5","f2f4","e5f4","g1f3","g7g5","h2h4","g5g4","f3e5"),"1.e4 e5 2.f4 exf4 3.Nf3 g5 4.h4 g4 5.Ne5","Mengorbankan kuda untuk serangan."),
        Gambit(12,"Allgaier Gambit","white",listOf("e2e4","e7e5","f2f4","e5f4","g1f3","g7g5","h2h4","g5g4","f3g5"),"1.e4 e5 2.f4 exf4 3.Nf3 g5 4.h4 g4 5.Ng5","Korban kuda agresif."),
        Gambit(13,"Cochrane Gambit","white",listOf("e2e4","e7e5","g1f3","g8f6","f3e5","d7d6","e5f7"),"1.e4 e5 2.Nf3 Nf6 3.Nxe5 d6 4.Nxf7","Petrov dengan korban kuda di f7."),
        Gambit(14,"Urusov Gambit","white",listOf("e2e4","e7e5","f1c4","g8f6","d2d4","e5d4","g1f3"),"1.e4 e5 2.Bc4 Nf6 3.d4 exd4 4.Nf3","Bishop's Opening dengan d4 dan Nf3."),
        Gambit(15,"Blackmar-Diemer Gambit","white",listOf("d2d4","d7d5","e2e4","d5e4","f2f3"),"1.d4 d5 2.e4 dxe4 3.f3","Korban pion untuk serangan."),
        Gambit(16,"Blackmar Gambit","white",listOf("d2d4","d7d5","e2e4","d5e4","f2f3","e4f3","g1f3"),"1.d4 d5 2.e4 dxe4 3.f3 exf3 4.Nxf3","Varian 3...exf3 4.Nxf3."),
        Gambit(17,"Staunton Gambit","white",listOf("d2d4","f7f5","e2e4"),"1.d4 f5 2.e4","Melawan Dutch Defense dengan e4."),
        Gambit(18,"Halloween Gambit","white",listOf("e2e4","e7e5","g1f3","b8c6","f3e5","c6e5","d2d4"),"1.e4 e5 2.Nf3 Nc6 3.Nxe5 Nxe5 4.d4","Korban kuda untuk pusat."),
        Gambit(19,"Italian Gambit","white",listOf("e2e4","e7e5","g1f3","b8c6","f1c4","f8c5","d2d4"),"1.e4 e5 2.Nf3 Nc6 3.Bc4 Bc5 4.d4","Giuoco Piano dengan d4 langsung."),
        Gambit(20,"Jerome Gambit","white",listOf("e2e4","e7e5","g1f3","b8c6","f1c4","f8c5","c4f7","e8f7"),"1.e4 e5 2.Nf3 Nc6 3.Bc4 Bc5 4.Bxf7+ Kxf7","Gambit legendaris agresif."),
        Gambit(21,"Vienna Gambit","white",listOf("e2e4","e7e5","b1c3","g8f6","f2f4"),"1.e4 e5 2.Nc3 Nf6 3.f4","Mirip King's Gambit."),
        Gambit(22,"Sicilian Wing Gambit","white",listOf("e2e4","c7c5","b2b4"),"1.e4 c5 2.b4","Korban pion b untuk kontrol pusat."),
        Gambit(23,"Bishop's Wing Gambit","white",listOf("e2e4","e7e5","b2b4"),"1.e4 e5 2.b4","Korban pion b langsung."),
        Gambit(24,"Tennison Gambit","white",listOf("g1f3","d7d5","e2e4","d5e4","f3g5"),"1.Nf3 d5 2.e4 dxe4 3.Ng5","Korban pion e untuk inisiatif."),
        Gambit(25,"Salvio Gambit","white",listOf("e2e4","e7e5","f2f4","e5f4","g1f3","g7g5","f1c4","g5g4","f3e5","d8h4","e1f1"),"1.e4 e5 2.f4 exf4 3.Nf3 g5 4.Bc4 g4 5.Ne5 Qh4+ 6.Kf1","King's Gambit dengan serangan cepat.")
    )
}
