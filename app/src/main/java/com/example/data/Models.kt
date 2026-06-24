package com.example.data

data class RadioStation(
    val id: String,
    val name: String,
    val genre: String,
    val location: String,
    val streamUrl: String,
    val imageUrl: String,
    val description: String
)

data class RadioProgram(
    val id: String,
    val title: String,
    val host: String,
    val timeSlot: String,
    val dayOfWeek: String, // "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"
    val stationId: String,
    val genre: String
)

object RadioData {
    val stations = listOf(
        RadioStation(
            id = "colares_fm",
            name = "Rádio Web Colares",
            genre = "Sucessos, Cultura & Notícias",
            location = "Colares, PA",
            streamUrl = "https://Sv15.hdradios.net:8284/;",
            imageUrl = "https://images.unsplash.com/photo-1598488035139-bdbb2231ce04?w=500&auto=format&fit=crop&q=60",
            description = "A sua rádio favorita de Colares! Levando o melhor da música, entretenimento de qualidade, notícias locais e as melhores vibrações na sintonia do sucesso."
        ),
        RadioStation(
            id = "mec_fm",
            name = "Rádio MEC FM Rio",
            genre = "Clássica, Instrumental & Jazz",
            location = "Rio de Janeiro, RJ",
            streamUrl = "https://radios.ebc.com.br/mecfm",
            imageUrl = "https://images.unsplash.com/photo-1511192336575-5a79af67a629?w=500&auto=format&fit=crop&q=60",
            description = "A rádio de música clássica do Brasil. Apresenta o melhor da música de concerto, óperas, jazz refinado, choro instrumental e as grandes produções eruditas do mundo."
        ),
        RadioStation(
            id = "kexp_fm",
            name = "KEXP Seattle",
            genre = "Indie, Rock & Alternativo",
            location = "Seattle, EUA",
            streamUrl = "https://kexp-mp3-128.streamguys1.com/kexp128.mp3",
            imageUrl = "https://images.unsplash.com/photo-1498038432885-c6f3f1b912ee?w=500&auto=format&fit=crop&q=60",
            description = "Uma das maiores rádios independentes do planeta. Descubra novos artistas de Rock, Indie, Synthwave, Hip-Hop e apresentações ao vivo que mudam o mundo da música."
        ),
        RadioStation(
            id = "lofi_fm",
            name = "Lofi Chill Radio",
            genre = "Lofi Beats, Foco & Estudo",
            location = "Sintonia Virtual",
            streamUrl = "https://stream.zeno.fm/f3b89b7pyd0uv",
            imageUrl = "https://images.unsplash.com/photo-1518173946687-a4c8a383392e?w=500&auto=format&fit=crop&q=60",
            description = "O canal perfeito para acompanhar suas sessões de estudo, trabalho ou simplesmente para relaxar após um dia longo. Batidas suaves, instrumentais de lofi e chillhop sem interrupções."
        )
    )

    val programs = listOf(
        RadioProgram(
            id = "p1",
            title = "Amanhecer Colares",
            host = "Locutor Colares",
            timeSlot = "07:00 - 09:00",
            dayOfWeek = "Segunda",
            stationId = "colares_fm",
            genre = "Sertanejo & Pop"
        ),
        RadioProgram(
            id = "p2",
            title = "Conexão Colares",
            host = "Ramon Costa",
            timeSlot = "12:00 - 14:00",
            dayOfWeek = "Quarta",
            stationId = "colares_fm",
            genre = "Notícias e Debates"
        ),
        RadioProgram(
            id = "p3",
            title = "Sons de Colares",
            host = "Fernanda Reis",
            timeSlot = "18:00 - 20:00",
            dayOfWeek = "Sexta",
            stationId = "colares_fm",
            genre = "Música Regional"
        ),
        RadioProgram(
            id = "p4",
            title = "Clássicos da Manhã",
            host = "Maestrina Clara",
            timeSlot = "08:00 - 10:00",
            dayOfWeek = "Terça",
            stationId = "mec_fm",
            genre = "Erudito"
        ),
        RadioProgram(
            id = "p5",
            title = "Clube do Jazz",
            host = "Artur Nogueira",
            timeSlot = "21:00 - 23:00",
            dayOfWeek = "Quinta",
            stationId = "mec_fm",
            genre = "Jazz & Soul"
        ),
        RadioProgram(
            id = "p6",
            title = "Ópera Completa",
            host = "Sofia Borges",
            timeSlot = "15:00 - 18:00",
            dayOfWeek = "Sábado",
            stationId = "mec_fm",
            genre = "Ópera"
        ),
        RadioProgram(
            id = "p7",
            title = "The Morning Show",
            host = "John Richards",
            timeSlot = "09:00 - 12:00",
            dayOfWeek = "Segunda",
            stationId = "kexp_fm",
            genre = "Indie Rock"
        ),
        RadioProgram(
            id = "p8",
            title = "Sonic Reducer",
            host = "DJ Shannon",
            timeSlot = "19:00 - 21:00",
            dayOfWeek = "Sábado",
            stationId = "kexp_fm",
            genre = "Punk & New Wave"
        ),
        RadioProgram(
            id = "p9",
            title = "Midday Beats",
            host = "Cheryl Waters",
            timeSlot = "13:00 - 16:00",
            dayOfWeek = "Sexta",
            stationId = "kexp_fm",
            genre = "Alternativo"
        ),
        RadioProgram(
            id = "p10",
            title = "Estudo Produtivo",
            host = "Beats Bot",
            timeSlot = "10:00 - 12:00",
            dayOfWeek = "Quarta",
            stationId = "lofi_fm",
            genre = "Chill Beats"
        ),
        RadioProgram(
            id = "p11",
            title = "Madrugada Lofi",
            host = "Sleepy Head",
            timeSlot = "00:00 - 04:00",
            dayOfWeek = "Domingo",
            stationId = "lofi_fm",
            genre = "Sleep Hop"
        ),
        RadioProgram(
            id = "p12",
            title = "Café & Beats",
            host = "DJ Café",
            timeSlot = "15:00 - 17:00",
            dayOfWeek = "Quinta",
            stationId = "lofi_fm",
            genre = "Relaxing Lofi"
        )
    )
}
