package io.github.gavinf97.easeoff;

/** Short indoor exercises, some with weights. Written as "name|how to do it". */
final class Moves {
    static final String[] ALL = {
        "15 squats|Feet shoulder-width apart. Sit back like there's a chair, then stand up tall.",
        "10 push-ups|Hands under your shoulders, body straight. Knees down is fine.",
        "30-second plank|Forearms down, squeeze your middle, don't let your hips sag.",
        "20 star jumps|Arms and legs out, then in. Land softly for whoever lives below.",
        "10 lunges each leg|Step forward, lower the back knee, push back up.",
        "30-second wall sit|Back flat on the wall, knees bent like you're on a chair.",
        "15 glute bridges|Lie on your back, feet flat. Push your hips up and pause at the top.",
        "20 calf raises|Up on your toes, hold for a second, lower slowly. Do it while the kettle boils.",
        "10 chair dips|Hands on a sturdy chair against a wall. Lower, then press up.",
        "30 seconds of high knees|Run on the spot and bring your knees up.",
        "20 mountain climbers|Push-up position. Drive one knee in at a time.",
        "8 slow burpees|Squat, step back, step in, stand. No need to jump.",
        "10 dead bugs each side|On your back, lower the opposite arm and leg. Keep your back flat.",
        "10 wall push-ups, then 10 more|Hands on the wall, step back, lean in and press out.",
        "Walk the stairs 5 times|No stairs? Two minutes of marching on the spot.",
        "1-minute stretch|Reach up, roll your shoulders, then fold down towards your toes.",
        "12 bicep curls each arm|Weights: elbows by your sides, lift slowly, lower slower.",
        "12 dumbbell rows each arm|Weights: one hand on a chair, flat back, pull your elbow to your hip.",
        "10 goblet squats|Weights: hold one at your chest and squat with your chest up.",
        "10 shoulder presses|Weights: start at your shoulders and press up without arching your back.",
        "10 Romanian deadlifts|Weights: soft knees, push your hips back, slide the weights down your legs.",
        "12 floor presses|Weights: lie on your back and press up from your chest.",
        "12 lateral raises|Weights: go light. Lift out to the side to shoulder height.",
        "One-minute weighted carry|Weights: hold one in each hand, stand tall and walk around the room.",
    };

    static String next(Store s) {
        return Jokes.deal(s, "move", ALL);
    }

    static String name(String move) {
        return move.substring(0, move.indexOf('|'));
    }

    static String how(String move) {
        return move.substring(move.indexOf('|') + 1);
    }
}
