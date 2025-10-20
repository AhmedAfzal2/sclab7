/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class SocialNetworkTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "xmed3", "til MAGA is stipud", d2);
    private static final Tweet tweet4 = new Tweet(4, "femist1", "why are men", d2);
    private static final Tweet tweet5 = new Tweet(5, "femist2", "why are men", d1);
    private static final Tweet tweet6 = new Tweet(6, "tsfan11", "omg @taylorswift girliee congratss", d2);
    private static final Tweet tweet7 = new Tweet(7, "politician101", "After a long night of talks mediated by @realdonaldtrump, I am pleased to announce that @narendramodi and @CMShehbaz have agreed to a FULL AND IMMEDIATE CEASEFIRE. Congratulations to both countries on using @common_sense and @great-1ntelligence. Thank you for your attention to this matter!", d2);
    private static final Tweet tweet8 = new Tweet(8, "freelancer", "custom videos email at surybae@gmail.com", d1);
    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }

    @Test
    public void testGuessFollowsGraphNoMentions() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>(Arrays.asList(tweet1, tweet2)));
        Map<String, Set<String>> expectedGraph = new HashMap<>();

        expectedGraph.put("alyssa", Collections.emptySet());
        expectedGraph.put("bbitdiddle", Collections.emptySet());

        assertEquals("expected graph", expectedGraph, followsGraph);
    }

    @Test
    public void testGuessFollowsGraphSingleMention() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>(Arrays.asList(tweet6)));

        assertEquals("single entry", 1, followsGraph.size());
        assertTrue("expected one author", followsGraph.containsKey("tsfan11"));
        assertEquals("expected one mention", Set.of("taylorswift"), followsGraph.get("tsfan11"));
    }

    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>(Arrays.asList(tweet6, tweet7)));
        Map<String, Set<String>> expectedGraph = new HashMap<>();
        expectedGraph.put("tsfan11", Set.of("taylorswift"));
        expectedGraph.put("politician101", Set.of("realdonaldtrump", "narendramodi", "CMShehbaz", "common_sense", "great-1ntelligence"));

        assertEquals("expected graph", expectedGraph, followsGraph);
    }

    
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected empty list", influencers.isEmpty());
    }

    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();

        // simulate return of user with no followers
        followsGraph.put("poorman", Collections.emptySet());

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertTrue("expected empty list", influencers.isEmpty());
    }

    @Test
    public void testInfluencersOneInfluencer() {
        Map<String, Set<String>> followsGraph = new HashMap<>();

        followsGraph.put("poorman", Collections.emptySet());
        followsGraph.put("tsfan11", Set.of("taylorswift", "richman"));
        followsGraph.put("tsfan2", Set.of("taylorswift", "richman"));
        followsGraph.put("thetsfan", Set.of("taylorswift"));
        followsGraph.put("ahmedafzal", Set.of("taylorswift"));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertEquals("expected one influencer", 1, influencers.size());
        assertTrue("expected influencer taylorswift", influencers.contains("taylorswift"));
    }

    @Test
    public void testInfluencersMultipleInfluencers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();

        followsGraph.put("poorman", Collections.emptySet());
        followsGraph.put("tsfan11", Set.of("taylorswift", "richman"));
        followsGraph.put("tsfan2", Set.of("taylorswift", "richman"));
        followsGraph.put("thetsfan", Set.of("taylorswift"));
        followsGraph.put("ahmedafzal", Set.of("taylorswift"));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertEquals("ordered two influencers", Arrays.asList("taylorswift", "richman"), influencers);
    }

    @Test
    public void testInfluencersMultipleInfluencersTied() {
        Map<String, Set<String>> followsGraph = new HashMap<>();

        followsGraph.put("poorman", Collections.emptySet());
        followsGraph.put("tsfan11", Set.of("taylorswift", "richman"));
        followsGraph.put("tsfan2", Set.of("taylorswift", "richman"));
        followsGraph.put("thetsfan", Set.of("taylorswift", "richman"));
        followsGraph.put("ahmedafzal", Set.of("taylorswift", "richman"));

        List<String> influencers = SocialNetwork.influencers(followsGraph);

        assertTrue("any order is acceptable", influencers.containsAll(Arrays.asList("taylorswift", "richman")));
        assertEquals("only two influencers", 2, influencers.size());
    }

    /*
     * Warning: all the tests you write here must be runnable against any
     * SocialNetwork class that follows the spec. It will be run against several
     * staff implementations of SocialNetwork, which will be done by overwriting
     * (temporarily) your version of SocialNetwork with the staff's version.
     * DO NOT strengthen the spec of SocialNetwork or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in SocialNetwork, because that means you're testing a
     * stronger spec than SocialNetwork says. If you need such helper methods,
     * define them in a different class. If you only need them in this test
     * class, then keep them in this test class.
     */

}
