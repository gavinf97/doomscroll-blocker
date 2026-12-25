package io.github.gavinf97.easeoff;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** The lines on the pop-ups. Each list is dealt like a deck: no repeats until it runs out. */
final class Jokes {
    // Shown on the 10-second pause.
    static final String[] OPEN_ANY = {
        "Your last two brain cells are holding hands. Don't do this to them.",
        "Attention span speedrun, any%. Current record holder: you.",
        "This is your prefrontal cortex. I'm begging, bestie.",
        "Opening {app}? In this economy? With this attention span?",
        "Nobody has ever closed {app} and said \"time well spent\".",
        "Your thumb did that by itself, didn't it?",
        "Brain rot loading… 10%. You can still cancel the download.",
        "Main characters don't scroll. They have a plot.",
        "Your screen time report is typing…",
        "Lock in. Not on {app}. On literally anything else.",
        "The algorithm missed you. That is not a compliment.",
        "-1000 aura if you open this for no reason.",
        "Quick check: is there a reason, or is it just vibes?",
        "Your dopamine receptors have asked to speak to a manager.",
        "Plot twist: there is nothing new on there.",
        "POV: you unlocked your phone to check the weather.",
        "Your neurons are in the group chat. They're worried.",
        "You opened this four minutes ago. The lore hasn't progressed.",
        "Certified yap farm ahead. Proceed with caution.",
        "Touch grass. It just dropped a new season.",
        "Your brain is a Ferrari and you're about to do doughnuts in a car park.",
        "It's giving \"I'll just check one thing\".",
        "Somewhere, a book is looking at you like a dog at the door.",
        "Be so for real right now.",
    };
    static final String[] OPEN_INSTAGRAM = {
        "Reels: where 'just one' goes to become 47.",
        "You're about to watch a stranger power-wash a driveway. Again.",
        "Nobody's life looks like that. Even their life doesn't look like that.",
        "Your ex's cousin's holiday can wait.",
        "The reel your mate sent will still be unfunny in an hour.",
        "Warning: may contain 12 podcast clips of men with microphones.",
        "Congratulations, you're about to be influenced into buying a lamp.",
        "Soft launch your day instead.",
        "Instagram called. It wants the rest of your frontal lobe.",
        "You don't need to know a golden retriever's morning routine.",
        "The Explore page is not a personality.",
        "Close friends story? More like close the app story.",
        "Ten people you met once are at brunch. You're all caught up.",
        "That audio will be stuck in your head until Easter.",
    };
    static final String[] OPEN_FACEBOOK = {
        "Your aunt has shared an AI picture of a dog made of bread. You're all caught up.",
        "Facebook? Unc behaviour detected.",
        "Someone from school is selling a couch. That's it. That's the feed.",
        "\"Is this still available?\" Your attention span isn't.",
        "Minion memes are not worth your one wild and precious life.",
        "A man named Declan is furious about bins. You can't help him.",
        "Do not enter the comments. The comments are the final boss.",
        "Local group update: did anyone else hear that bang?",
        "It's somebody's birthday. You haven't spoken since 2014. Let it go.",
        "You're about to read 90 replies about a pothole.",
        "Marketplace side quest detected. You do not need a third air fryer.",
        "Entering the boomer dimension. Wi-Fi may be stronger than the facts.",
        "Someone is 'so angry right now, don't ask'. Don't ask.",
        "Facebook in {year}. Blink twice if you need help.",
    };
    static final String[] OPEN_YOUTUBE = {
        "'What's up guys' is not going to fix your life.",
        "You came for one tutorial. You'll leave knowing how submarines work.",
        "Shorts are just long videos with their dignity removed.",
        "The thumbnail man is shocked. He's always shocked.",
        "This video could have been a sentence.",
        "Smash that close button.",
        "Your watch-later list is old enough to vote.",
        "It's a 40-minute video essay about a biscuit, isn't it?",
    };
    static final String[] OPEN_CHROME = {
        "You have 63 tabs open. Your brain is the one playing the music.",
        "The news will still be bad later. It's very reliable like that.",
        "Quick search, or the start of a three-hour side quest?",
        "Discover has nothing left to discover.",
        "Breaking news: local person opens browser, forgets why.",
        "Googling it is fine. Living there isn't.",
    };

    // Shown when time is up.
    static final String[] STAY_ANY = {
        "{min} minutes in {app}. Your brain is now al dente.",
        "Your attention span has left the chat.",
        "Chat, are we cooked? Yes. For {min} minutes now.",
        "Side quest over. The main quest misses you.",
        "Your brain just asked for the Wi-Fi password to leave.",
        "Brain cell count: 2. They've stopped speaking.",
        "That's enough internet for you, champ.",
        "You've scrolled about a football pitch. No goals.",
        "Nothing on here has been good for {min} minutes. Be honest.",
        "Aura check: concerning.",
        "Your thumb has done more cardio than you today.",
        "This is the bit where the main character puts the phone down.",
        "Bro is speedrunning cognitive decline.",
        "Name one thing you saw {min} minutes ago. Exactly.",
        "Your posture is now a question mark. So are your choices.",
        "The feed has no end. You do have a bedtime.",
        "Skibidi off this app, respectfully.",
        "Your future self has left a one-star review.",
        "Loading thought… thought not found.",
        "Grass: untouched. Water: undrunk. Thumb: elite.",
        "The algorithm is winning and it doesn't even have hands.",
        "You're not cooking. You're the one in the pan.",
        "Rizz can't save you from this screen-time report.",
        "Low-key time to go. High-key time to go, actually.",
    };
    static final String[] STAY_YOUTUBE = {
        "{min} minutes deep. You now own a small opinion about bridges.",
        "The next video starts in 5… no it doesn't.",
        "Like, comment and unsubscribe from this behaviour.",
        "This video was sponsored by your deadline.",
        "You've watched a man restore a rusty axe. You don't own an axe.",
        "Autoplay is driving and it doesn't have a licence.",
        "Shorts have shortened everything, including your attention.",
        "You're {min} minutes into a rabbit hole. The rabbit left.",
        "Skip ad? Skip app.",
        "Let's get straight into it: close YouTube.",
        "The comments are saying 'who's here in {year}'. Not you. Go.",
        "You are now 3% qualified to fly a plane. That's plenty.",
        "Your recommended page is worried about you.",
        "Ring the bell. Class is over.",
        "MrBeast has enough views. You have things to do.",
        "Ten-hour lo-fi stream, zero hours of studying.",
    };
    static final String[] STAY_CHROME = {
        "{min} minutes of news. The world is still like that.",
        "You've read the headline. The article is the headline, but slower.",
        "Doomscrolling won't let you win at doom.",
        "New tab, same you. Close it.",
        "Accept all cookies? Go and eat a real one.",
        "You were looking something up. What was it? Exactly.",
        "'You won't believe number 7.' You won't remember it either.",
        "Tab count: yes. Purpose: no.",
        "Breaking: man still scrolling after {min} minutes. More at never.",
        "The news cycle is a cycle. You can get off the bike.",
        "Incognito can't hide you from yourself.",
        "You've reached the bottom of the internet. It was an advert.",
        "This page wants to send notifications. So does your brain.",
        "Refreshing it won't refresh you.",
        "The live blog will live without you.",
        "Even the dinosaur game is a healthier choice.",
    };
    static final String[] STAY_INSTAGRAM = {
        "{min} minutes of Reels. You've aged about nine.",
        "You've double-tapped enough. Now tap out.",
        "You just watched a recipe you will never, ever make.",
        "Reel it in.",
        "This isn't content any more. It's wallpaper with audio.",
        "Your story: 'was on Instagram'. Compelling.",
        "Someone's gym selfie has been in your eyes for too long.",
        "New filter just dropped: going outside.",
        "The reels are now showing you the same dog. It's a sign.",
        "Unfollow this behaviour.",
        "You've seen 60 lives in {min} minutes. Go live one.",
        "Not another 'day in my life'. Go and have a day in yours.",
    };
    static final String[] STAY_FACEBOOK = {
        "{min} minutes on Facebook. That's 40 in human years.",
        "You're one comment away from arguing with a man called Nigel.",
        "Poke yourself. Then leave.",
        "The couch on Marketplace has been sold. You're free.",
        "Status update: leaving.",
        "Relationship status with this app: it's embarrassing.",
        "You've read a full argument about hedges. Seek sunlight.",
        "People you may know: the outdoors.",
        "That video of the pressure washer doesn't have an ending.",
        "Log off before you share a missing dog from 2017.",
        "The bins debate has entered overtime. Leave the stadium.",
        "Your attention span has been marked safe from nothing.",
    };
    static final String[] READ = {
        "Books: long-form content with no ads and a plot.",
        "Your Kindle has infinite aura and no comments section.",
        "Try reading. It's like scrolling, but it goes somewhere.",
        "One page. That's the whole deal.",
        "Reading is the original doomscroll, minus the doom.",
        "Your Kindle is at 84% and lonely.",
        "A chapter beats 40 reels. That's just maths.",
        "Books can't autoplay. Suspiciously respectful.",
        "Plot twist: your current book has plot twists.",
        "Give those two brain cells a bedtime story.",
        "Be mysterious. Be seen with a book.",
        "Swipe to turn the page. You already know the move.",
    };

    private static final Random RND = new Random();

    static String line(Store s, SessionEngine.Rule r, boolean opening, int minutes, int year) {
        String[] own;
        switch (r.pkg) {
            case Store.INSTAGRAM: own = opening ? OPEN_INSTAGRAM : STAY_INSTAGRAM; break;
            case Store.FACEBOOK: own = opening ? OPEN_FACEBOOK : STAY_FACEBOOK; break;
            case Store.YOUTUBE: own = opening ? OPEN_YOUTUBE : STAY_YOUTUBE; break;
            case Store.CHROME: own = opening ? OPEN_CHROME : STAY_CHROME; break;
            default: own = null;
        }
        boolean useOwn = own != null && RND.nextInt(10) < 7;
        String line = useOwn
                ? deal(s, (opening ? "open." : "stay.") + r.pkg, own)
                : deal(s, opening ? "open" : "stay", opening ? OPEN_ANY : STAY_ANY);
        return fill(line, r.name, minutes, year);
    }

    static String fill(String line, String app, int minutes, int year) {
        String out = line.replace("{app}", app).replace("{year}", String.valueOf(year));
        if (minutes == 1) out = out.replace("{min} minutes", "1 minute");
        return out.replace("{min}", String.valueOf(minutes));
    }

    static String read(Store s) {
        return deal(s, "read", READ);
    }

    private static String deal(Store s, String key, String[] lines) {
        String left = s.text("deck." + key);
        List<Integer> deck = new ArrayList<>();
        for (String n : left.split(",")) {
            if (n.isEmpty()) continue;
            int i = Integer.parseInt(n);
            if (i < lines.length) deck.add(i);
        }
        if (deck.isEmpty()) {
            for (int i = 0; i < lines.length; i++) deck.add(i);
            Collections.shuffle(deck, RND);
        }
        int pick = deck.remove(0);
        StringBuilder b = new StringBuilder();
        for (int i : deck) b.append(i).append(',');
        s.text("deck." + key, b.toString());
        return lines[pick];
    }
}
