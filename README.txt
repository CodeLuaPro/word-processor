to run with a different locale, append --args="--locale=<locale name>"
for example: ./gradlew run --args="--locale=ru-ru" (this is the supported translation)

to build the plugins, run the following:
./gradlew FindPlugin:build && ./gradlew DatePlugin:build

The script may take a minute to load. I am not sure why that is, but I am assuming it is because the program needs time to build the context.