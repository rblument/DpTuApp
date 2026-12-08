/*
 * DPTu: Dynamic Programming Tutor
 *
 *  (C) Johanna & Richard Blumenthal, All rights reserved
 *
 *  Unauthorized use, duplication or distribution without the authors'
 *  permission is strictly prohibited.
 *
 *  Unless required by applicable law or agreed to in writing, this
 *  software is distributed on an "AS IS" basis without warranties
 *  or conditions of any kind, either expressed or implied.
 */
package edu.regis.dptu.test;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import edu.regis.dptu.model.ProblemKind;

public class ProblemKindTest {

    @Test
    public void testTitle() {
        assertEquals("Longest Common Subsequence", ProblemKind.LCS_PROBLEM.title());
    }

    @Test
    public void testTransitiveClosureTitle() {
        assertEquals("Transitive Closure", ProblemKind.TRANSITIVE_CLOSURE.title());
        assertEquals(ProblemKind.TRANSITIVE_CLOSURE, ProblemKind.valueOf("TRANSITIVE_CLOSURE"));
    }
}
