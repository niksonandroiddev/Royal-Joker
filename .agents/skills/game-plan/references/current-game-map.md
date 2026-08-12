# Current Game Map

## Feature areas

- `app/src/main/java/com/slsmus/a/feature/menu/**`
- `app/src/main/java/com/slsmus/a/feature/levels/**`
- `app/src/main/java/com/slsmus/a/feature/game/**`
- `app/src/main/java/com/slsmus/a/feature/shop/**`
- `app/src/main/java/com/slsmus/a/feature/records/**`
- `app/src/main/java/com/slsmus/a/feature/info/**`

## Shared layers used by the game

- `app/src/main/java/com/slsmus/a/core/designsystem/**`
- `app/src/main/java/com/slsmus/a/core/navigation/Routes.kt`
- `app/src/main/java/com/slsmus/a/domain/model/**`
- `app/src/main/java/com/slsmus/a/domain/repository/GameRepository.kt`
- `app/src/main/java/com/slsmus/a/data/repository/GameRepositoryImpl.kt`
- `app/src/main/java/com/slsmus/a/data/local/datastore/PlayerProgressDataSource.kt`

## Existing game shape

- menu screen
- level select
- gameplay screen
- records screen
- shop screen
- info screen

## Planning rule

Treat the game layer as its own product surface.
Do not let gray integration decisions blur the game plan.
