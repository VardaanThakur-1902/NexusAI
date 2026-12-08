3. Android Clean Architecture
   Our Android application will use three major architectural layers.


flowchart TB
subgraph PRESENTATION["PRESENTATION LAYER"]
SCREENS["Compose Screens"]
STATE["ViewModels + UI State"]
NAV["Navigation"]
SCREENS --> STATE
STATE --> NAV
end

    subgraph DOMAIN["DOMAIN LAYER"]
        MODELS["Domain Models"]
        USECASES["Use Cases"]
        REPOS["Repository Interfaces"]
        MODELS --> USECASES
        USECASES --> REPOS
    end

    subgraph DATA["DATA LAYER"]
        REPOIMPL["Repository Implementations"]
        REMOTE["Remote Data Sources"]
        LOCAL["Local Data Sources"]
        API["Retrofit API"]
        ROOM["Room Database"]
        REPOIMPL --> REMOTE
        REPOIMPL --> LOCAL
        REMOTE --> API
        LOCAL --> ROOM
    end

    PRESENTATION --> DOMAIN
    DATA --> DOMAIN

