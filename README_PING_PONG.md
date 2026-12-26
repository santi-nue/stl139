# Ping Pong

A simple one-player Ping Pong game that runs inside the JS Runner Android app.

The player controls the bottom paddle by dragging on the screen. The computer controls the top paddle. The first player to reach 5 points wins.

## Features

- One-player game against a computer opponent.
- Touch controls: drag anywhere to move your paddle.
- Ball speed increases slightly after each hit.
- Hitting near the paddle edge adds horizontal spin.
- Score tracking for both players.
- First to 5 points wins.
- Tap to restart after the game ends.
- Runs entirely from a local JavaScript file.
- No internet connection required.

## Requirements

- The JS Runner Android app.
- A local file containing the game code, for example `ping-pong.js`.

## How to play

1. Open **JS Runner**.
2. Tap **Choose JavaScript file**.
3. Select `ping-pong.js`.
4. Drag left or right on the screen to move the green paddle.
5. Hit the ball past the red computer paddle to score.
6. The first player to reach 5 points wins.
7. Tap the screen after the game ends to restart.

## Game rules

- The player controls the bottom paddle.
- The computer controls the top paddle.
- The ball bounces off the left and right walls.
- A point is scored when the ball passes the opponent's paddle.
- The computer serves after you score.
- You serve after the computer scores.
- Reaching 5 points ends the game.

## Controls

| Action | Control |
|---|---|
| Move player paddle | Drag left or right on the screen |
| Restart after game over | Tap the screen |
| Pause | Not available |

## Save the game file

Create a file named:

```text
ping-pong.js
```

Paste the complete code below into that file. Then select it from the app's file picker.

## Full JavaScript code

```javascript
document.body.innerHTML = "";
document.body.style.margin = "0";
document.body.style.overflow = "hidden";
document.body.style.background = "#0b0f14";

const canvas = document.createElement("canvas");
document.body.appendChild(canvas);

const ctx = canvas.getContext("2d");

const WIN_SCORE = 5;

let W = 0;
let H = 0;
let playerScore = 0;
let aiScore = 0;
let gameOver = false;
let winner = "";

const player = {
    w: 110,
    h: 16,
    x: 0,
    y: 0
};

const ai = {
    w: 110,
    h: 16,
    x: 0,
    y: 30
};

const ball = {
    x: 0,
    y: 0,
    r: 10,
    vx: 0,
    vy: 0
};

function clamp(value, min, max) {
    return Math.max(min, Math.min(max, value));
}

function resize() {
    W = canvas.width = window.innerWidth;
    H = canvas.height = window.innerHeight;

    player.y = H - 46;
    ai.y = 30;

    player.x = clamp(player.x, 0, W - player.w);
    ai.x = clamp(ai.x, 0, W - ai.w);
}

function resetBall(direction) {
    ball.x = W / 2;
    ball.y = H / 2;

    const angle = (Math.random() - 0.5) * 0.9;
    const speed = 4.2;

    ball.vx = Math.sin(angle) * speed;
    ball.vy = Math.cos(angle) * speed * direction;
}

function resetGame() {
    playerScore = 0;
    aiScore = 0;
    gameOver = false;
    winner = "";

    player.x = W / 2 - player.w / 2;
    ai.x = W / 2 - ai.w / 2;

    resetBall(-1);
}

function addPoint(who) {
    if (who === "player") {
        playerScore++;
    } else {
        aiScore++;
    }

    if (playerScore >= WIN_SCORE || aiScore >= WIN_SCORE) {
        gameOver = true;
        winner = playerScore >= WIN_SCORE ? "You win!" : "CPU wins!";
        return;
    }

    // Serve toward the player who just conceded the point.
    resetBall(who === "player" ? 1 : -1);
}

function update(delta) {
    if (gameOver) return;

    ball.x += ball.vx * delta;
    ball.y += ball.vy * delta;

    // Bounce off the left and right walls.
    if (ball.x - ball.r < 0) {
        ball.x = ball.r;
        ball.vx = Math.abs(ball.vx);
    }

    if (ball.x + ball.r > W) {
        ball.x = W - ball.r;
        ball.vx = -Math.abs(ball.vx);
    }

    // Move the computer paddle toward the ball.
    const aiCenter = ai.x + ai.w / 2;
    const aiSpeed = 4.0 * delta;

    if (Math.abs(ball.x - aiCenter) > 5) {
        ai.x += Math.sign(ball.x - aiCenter) *
            Math.min(aiSpeed, Math.abs(ball.x - aiCenter));
    }

    ai.x = clamp(ai.x, 0, W - ai.w);

    // Computer paddle collision.
    if (
        ball.vy < 0 &&
        ball.y - ball.r <= ai.y + ai.h &&
        ball.y + ball.r >= ai.y &&
        ball.x >= ai.x - ball.r &&
        ball.x <= ai.x + ai.w + ball.r
    ) {
        ball.y = ai.y + ai.h + ball.r;
        ball.vy = Math.abs(ball.vy) * 1.03;

        const hit = (ball.x - (ai.x + ai.w / 2)) / (ai.w / 2);
        ball.vx = clamp(ball.vx + hit * 1.0, -7, 7);
    }

    // Player paddle collision.
    if (
        ball.vy > 0 &&
        ball.y + ball.r >= player.y &&
        ball.y - ball.r <= player.y + player.h &&
        ball.x >= player.x - ball.r &&
        ball.x <= player.x + player.w + ball.r
    ) {
        ball.y = player.y - ball.r;
        ball.vy = -Math.abs(ball.vy) * 1.03;

        const hit = (ball.x - (player.x + player.w / 2)) / (player.w / 2);
        ball.vx = clamp(ball.vx + hit * 1.4, -7, 7);
    }

    // Player scores when the ball passes the computer paddle.
    if (ball.y + ball.r < 0) {
        addPoint("player");
        return;
    }

    // Computer scores when the ball passes the player paddle.
    if (ball.y - ball.r > H) {
        addPoint("ai");
    }
}

function draw() {
    ctx.fillStyle = "#0b0f14";
    ctx.fillRect(0, 0, W, H);

    // Center net.
    ctx.strokeStyle = "rgba(255, 255, 255, 0.25)";
    ctx.lineWidth = 2;
    ctx.setLineDash();[10]
    ctx.beginPath();
    ctx.moveTo(0, H / 2);
    ctx.lineTo(W, H / 2);
    ctx.stroke();
    ctx.setLineDash([]);

    // Computer paddle.
    ctx.fillStyle = "#ff5252";
    ctx.fillRect(ai.x, ai.y, ai.w, ai.h);

    // Player paddle.
    ctx.fillStyle = "#4caf50";
    ctx.fillRect(player.x, player.y, player.w, player.h);

    // Ball.
    ctx.beginPath();
    ctx.arc(ball.x, ball.y, ball.r, 0, Math.PI * 2);
    ctx.fillStyle = "#ffffff";
    ctx.fill();

    // Scores.
    ctx.fillStyle = "#ffffff";
    ctx.font = "bold 22px sans-serif";
    ctx.textAlign = "left";
    ctx.fillText("CPU  " + aiScore, 20, 34);
    ctx.fillText("YOU  " + playerScore, 20, H - 20);

    // Instructions.
    if (!gameOver) {
        ctx.textAlign = "center";
        ctx.font = "16px sans-serif";
        ctx.fillStyle = "rgba(255, 255, 255, 0.55)";
        ctx.fillText("Drag to move your paddle", W / 2, H / 2 + 30);
    }

    // Game over screen.
    if (gameOver) {
        ctx.fillStyle = "rgba(0, 0, 0, 0.75)";
        ctx.fillRect(0, 0, W, H);

        ctx.textAlign = "center";

        ctx.fillStyle = "#ffffff";
        ctx.font = "bold 38px sans-serif";
        ctx.fillText(winner, W / 2, H / 2 - 20);

        ctx.font = "20px sans-serif";
        ctx.fillText(
            "Final score: " + playerScore + " - " + aiScore,
            W / 2,
            H / 2 + 25
        );

        ctx.fillText("Tap to play again", W / 2, H / 2 + 70);
    }
}

function movePlayer(clientX) {
    const rect = canvas.getBoundingClientRect();
    const x = clientX - rect.left - player.w / 2;

    player.x = clamp(x, 0, W - player.w);
}

canvas.style.touchAction = "none";

canvas.addEventListener("pointermove", (event) => {
    movePlayer(event.clientX);
});

canvas.addEventListener("pointerdown", (event) => {
    if (gameOver) {
        resetGame();
    } else {
        movePlayer(event.clientX);
    }
});

window.addEventListener("resize", () => {
    resize();
});

let lastTime = performance.now();

function loop(now) {
    const delta = Math.min((now - lastTime) / 16.67, 3);
    lastTime = now;

    update(delta);
    draw();

    requestAnimationFrame(loop);
}

resize();
resetGame();
requestAnimationFrame(loop);

"Ping pong started";
```

## How it works

- A full-screen `<canvas>` is created inside the WebView.
- The player paddle follows your drag position.
- The computer paddle moves toward the ball at a limited speed.
- Ball movement uses horizontal and vertical velocity.
- Paddle collisions reverse the ball's vertical direction.
- Hitting near the paddle edge adds horizontal spin.
- The ball's speed increases slightly after each paddle hit.
- `requestAnimationFrame()` runs the game loop.
- The WebView starts the file using `evaluateJavascript()` [2].

## Customization

### Change the winning score

Find:

```javascript
const WIN_SCORE = 5;
```

Change `5` to another number, such as `10`.

### Make the game easier

Reduce the computer paddle speed:

```javascript
const aiSpeed = 4.0 * delta;
```

For example:

```javascript
const aiSpeed = 2.8 * delta;
```

A lower number makes the computer slower and easier to beat.

### Make the game harder

Increase the computer paddle speed:

```javascript
const aiSpeed = 5.5 * delta;
```

### Change paddle size

Find the player paddle:

```javascript
const player = {
    w: 110,
    h: 16,
    x: 0,
    y: 0
};
```

Increase `w` for a wider paddle or decrease it for a harder game.

### Change the ball speed

Find:

```javascript
const speed = 4.2;
```

Increase it for a faster game, or decrease it for a slower game.

### Change the colors

The main colors are defined in the drawing code:

```javascript
ctx.fillStyle = "#ff5252"; // computer paddle
ctx.fillStyle = "#4caf50"; // player paddle
ctx.fillStyle = "#ffffff"; // ball and text
ctx.fillStyle = "#0b0f14"; // background
```

Replace these hex values with your preferred colors.

## Troubleshooting

### The game does not appear

Make sure you selected the correct file and that it contains the complete JavaScript code. The app should display a dark screen with a dashed center line.

### The paddle does not move

Drag directly on the game area. The game uses pointer events, which support both touch and mouse input.

### The game restarts unexpectedly

The game only restarts when you tap after the game-over screen appears. Check that the file was not reloaded by the app.

### The game feels too fast or too slow

Adjust the ball speed or computer paddle speed using the customization section above.

### The screen does not fill the display

The game uses `window.innerWidth` and `window.innerHeight`. If the WebView does not fill the screen, check the app layout. The provided `MainActivity` uses a full-height WebView below the file-picker button.

## License

This game is provided for educational and personal use.
