<p align="center">
  <img src="assets/logo.png" alt="Logo do BarberDesk" width="120">
</p>

<h1 align="center">BarberDesk</h1>

<p align="center">Sistema desktop de gestão para barbearia: agenda, clientes, serviços, barbeiros, pagamentos e relatórios em um só lugar.</p>

---

## Download e execução

Os executáveis prontos estão na pasta [`executavel/`](executavel):

| Arquivo | Como usar |
|---|---|
| [`executavel/BarberDesk/BarberDesk.exe`](executavel/BarberDesk) | **Versão portátil para Windows** (ícone com a logo). Baixe a pasta `executavel/BarberDesk` inteira e dê dois cliques no `BarberDesk.exe`. Já vem com Java e banco de dados embutidos, então não precisa instalar nada. |
| [`executavel/BarberDesk.jar`](executavel/BarberDesk.jar) | Executável Java. Rode com `java -jar BarberDesk.jar` (requer Java 17+ e MySQL/XAMPP ligado). |

Para baixar tudo de uma vez: botão **Code › Download ZIP** e, depois de extrair, abra `executavel\BarberDesk\BarberDesk.exe`.

## Telas

| Login | Início (painel) |
|---|---|
| ![Login](docs/telas/login.png) | ![Início](docs/telas/inicio.png) |

A logo do BarberDesk aparece na tela de abertura (splash), no login, no menu lateral, na barra de título das janelas e no ícone do `BarberDesk.exe`.

## Funcionalidades

- Login com perfis **Administrador** e **Barbeiro** (senhas com hash)
- Painel inicial com indicadores do dia e do mês
- Agenda do dia em linha do tempo, por barbeiro
- Agendamentos com vários serviços, controle de conflito de horário e status
- Cadastro de clientes (com histórico), serviços, barbeiros e horários de funcionamento
- Pagamentos e relatórios (gráfico e exportação CSV)
- Configurações da barbearia, usuários e backup do banco
- Banco de dados **MariaDB embutido** na versão portátil (não precisa instalar MySQL/XAMPP)

## Tecnologias

- Java 17 + Swing com [FlatLaf](https://www.formdev.com/flatlaf/) 3.4.1
- MySQL Connector/J 8.3.0
- MariaDB (embutido na versão portátil) ou MySQL/XAMPP
- Arquitetura em camadas: `config`, `model`, `dao`, `service`, `ui`, `util`

## Estrutura

```
src/main/java/br/com/barberdesk/   código-fonte
src/main/resources/                logo, script SQL e configuração padrão
database/barberdesk.sql            script do banco de dados
assets/                            logo (PNG) e ícone do .exe (ICO)
lib/                               bibliotecas usadas no build sem Maven
empacotamento/mariadb/             MariaDB embutido na versão portátil
build.bat                          gera dist/BarberDesk.jar
empacotar.bat                      gera dist/BarberDesk/BarberDesk.exe (com a logo)
executavel/                        executáveis prontos (.jar e .exe portátil)
```

## Como gerar o executável (.jar)

Requer **JDK 17+**.

```bat
build.bat
java -jar dist\BarberDesk.jar
```

Ou com Maven: `mvn package` (gera `target/BarberDesk.jar`).

Executando só o `.jar`, o sistema usa um MySQL local (XAMPP/WAMP) na porta 3306. Se não conseguir conectar, ele abre uma tela para ajustar servidor, porta, usuário e senha. O banco `barberdesk` é criado automaticamente.

## Como gerar o BarberDesk.exe (versão portátil)

```bat
empacotar.bat
```

O resultado é a pasta `dist\BarberDesk\`, com o `BarberDesk.exe` (ícone com a logo), o Java embutido e o MariaDB embutido. Basta copiar a pasta para outro computador e abrir o `.exe`: não precisa instalar Java nem MySQL.

## Acesso inicial

| Perfil | Login | Senha |
|---|---|---|
| Administrador | `henrique@barbearia.com` | `123456` |

Troque a senha em **Configurações › Usuários** depois do primeiro acesso.

## Equipe

Projeto de Extensão (4º período), UniRios.

- Kauã Gabriel Vitor Gomes
- Cristhian Mateus
