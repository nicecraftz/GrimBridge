# GrimBridge

GrimBridge lets [Grim Anticheat](https://github.com/GrimAnticheat/Grim) punishment commands run on your
**BungeeCord or Velocity proxy** instead of on the backend server, so bans and kicks apply network-wide.

One jar works on Spigot/Paper, BungeeCord and Velocity.

## Requirements
- Java 25
- Grim Anticheat on each backend server (Grim API 1.6 or newer)
- BungeeCord or Velocity as the proxy

## Installation
1. Download the jar from the [releases tab](https://github.com/nicecraftz/GrimBridge/releases).
2. Put the same jar in the `plugins` folder of the proxy **and** of every backend server running Grim.
3. Restart the proxy and the servers.
4. On the proxy, review `plugins/GrimBridge/allowed-commands.txt` (see [Security](#security)).

## Usage
In Grim's punishment config, start a command with `proxy:` to run it on the proxy:

```yaml
Punishments:
  Combat:
    remove-violations-after: 300
    checks:
      - "Killaura"
      - "Aim"
    commands:
      - "5:0 proxy:kick %player% Unfair advantage"
      - "10:0 proxy:ban %player% cheating"
```

Commands without the prefix run on the backend server as usual.

## How it works
1. When Grim runs a command that starts with `proxy:`, GrimBridge on the backend stops it from running there,
   removes the prefix and sends the rest to the proxy as a plugin message on the `grimbridge:msg` channel.
2. Plugin messages travel over a player's connection. GrimBridge uses the punished player if they're still
   online, otherwise any other player. If nobody is online (for example the cheater was the last player and got
   kicked), the command is queued and sent as soon as someone joins.
3. The proxy accepts the message only from a backend server (messages from players' clients are refused), checks
   the command against `allowed-commands.txt`, and runs it as the proxy console.

## Configuration

### Backend: `plugins/GrimBridge/config.yml`
| Option | Default | Description |
| --- | --- | --- |
| `prefix` | `proxy:` | Grim commands starting with this are sent to the proxy. Not case-sensitive. |
| `duplicate-window-seconds` | `10` | Ignore the same command for the same player if Grim fires it again within this time. Different commands are always sent. `0` disables this. |

### Proxy: `plugins/GrimBridge/allowed-commands.txt` (Velocity: `plugins/grimbridge/`)
One command label per line, for example `ban` or `litebans:ban`. Matching ignores case. Only commands whose
first word is listed are run; everything else is refused and logged. The default list covers common punishment
commands (`ban`, `tempban`, `ipban`, `tempipban`, `banip`, `kick`, `mute`, `tempmute`, `warn`).

## Security
The proxy runs the commands it receives as console, so GrimBridge limits who can send them and what they can be:

- Messages are only accepted from backend servers. A player's client can't send commands through GrimBridge.
- Only commands listed in `allowed-commands.txt` run. This protects the proxy if a backend server is compromised,
  or if another plugin on a backend sends messages on the GrimBridge channel. A line containing only `*` allows
  every command, but that gives any backend full control of the proxy console.

## Building
```sh
./gradlew build
```
The plugin jar is written to `build/libs/`. Building needs JDK 25 installed.

## Issues
If you find a problem, join the [Discord server](https://discord.gg/ZYvdE9hYz8) and report it, or fix it
yourself and open a pull request :)
