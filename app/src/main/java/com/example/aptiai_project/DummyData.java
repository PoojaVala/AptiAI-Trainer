package com.example.aptiai_project;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DummyData {

    public static List<FeatureCard> homeFeatures() {
        return Arrays.asList(
                new FeatureCard("Aptitude Practice", "Quant • Logical • Verbal", R.drawable.ic_logo, PracticeCategoryActivity.class),
                new FeatureCard("AI Interview", "AI-Powered Mock Interview", R.drawable.ic_logo, AiInterviewHomeActivity.class),
                new FeatureCard("Student Vault", "Formulas & Concepts Library", R.drawable.ic_logo, AiResponseActivity.class),
                new FeatureCard("Mock Test", "Topic-wise • Timed", R.drawable.ic_logo, MockTestTopicSelectionActivity.class)
        );
    }

    public static List<Category> categories() {
        List<Category> list = new ArrayList<>();
        list.add(new Category("Quantitative Aptitude", "Arithmetic, Algebra, Geometry", 12));
        list.add(new Category("Logical Reasoning", "Puzzles, Series, Relations", 12));
        list.add(new Category("Verbal Ability", "Grammar, Vocabulary, Reading", 8));
        return list;
    }

    public static List<Question> sampleQuestions(String topic) {
        List<Question> allQuestions = new ArrayList<>();

        if (topic.equalsIgnoreCase("Full Mock Test")) {
            allQuestions.addAll(sampleQuestions("Quantitative Aptitude"));
            allQuestions.addAll(sampleQuestions("Logical Reasoning"));
            allQuestions.addAll(sampleQuestions("Verbal Ability"));
            Collections.shuffle(allQuestions);
            return allQuestions;
        }

        if (topic.equalsIgnoreCase("Quantitative Mock")) {
            allQuestions.addAll(sampleQuestions("Quantitative Aptitude"));
            Collections.shuffle(allQuestions);
            return allQuestions;
        }

        if (topic.equalsIgnoreCase("Logical Mock")) {
            allQuestions.addAll(sampleQuestions("Logical Reasoning"));
            Collections.shuffle(allQuestions);
            return allQuestions;
        }

        if (topic.equalsIgnoreCase("Verbal Mock")) {
            allQuestions.addAll(sampleQuestions("Verbal Ability"));
            Collections.shuffle(allQuestions);
            return allQuestions;
        }

        if (topic.equalsIgnoreCase("Daily Challenge")) {
            allQuestions.addAll(sampleQuestions("Quantitative Aptitude"));
            allQuestions.addAll(sampleQuestions("Logical Reasoning"));
            allQuestions.addAll(sampleQuestions("Verbal Ability"));

            // Use the current date as a seed to ensure the set changes every day
            // but remains consistent for the same day.
            java.util.Calendar cal = java.util.Calendar.getInstance();
            long seed = cal.get(java.util.Calendar.YEAR) * 10000L +
                    (cal.get(java.util.Calendar.MONTH) + 1) * 100L +
                    cal.get(java.util.Calendar.DAY_OF_MONTH);

            Collections.shuffle(allQuestions, new java.util.Random(seed));

            // Return a set of 10 unique questions for the day
            if (allQuestions.size() > 10) {
                return new ArrayList<>(allQuestions.subList(0, 10));
            }
            return allQuestions;
        }

        // --- QUANTITATIVE APTITUDE TOPICS ---
        if (topic.equalsIgnoreCase("Number System")) {
            allQuestions.add(new Question("The sum of two numbers is 25 and their difference is 13. Find their product.", Arrays.asList("104", "114", "315", "325"), 1, Arrays.asList("x+y=25, x-y=13. Adding gives 2x=38, x=19. Then y=6."), "Product = 19 * 6 = 114.", "Quantitative"));
            allQuestions.add(new Question("If 1/5 of a number is 20, then 4/5 of that same number is:", Arrays.asList("40", "60", "80", "100"), 2, Arrays.asList("Full number = 20 * 5 = 100."), "4/5 of 100 = 80.", "Quantitative"));
            allQuestions.add(new Question("A number consists of two digits whose sum is 8. If 18 is added to the number, the digits are reversed. The number is:", Arrays.asList("35", "53", "44", "26"), 0, Arrays.asList("Let number be 10x+y. x+y=8. (10x+y)+18 = 10y+x."), "9y-9x=18 => y-x=2. Solving with x+y=8 gives x=3, y=5. Number is 35.", "Quantitative"));
            allQuestions.add(new Question("What is the difference between the local value and the face value of 7 in the numeral 657905?", Arrays.asList("0", "7898", "6993", "None"), 2, Arrays.asList("Local value = 7000. Face value = 7."), "Difference = 7000 - 7 = 6993.", "Quantitative"));
            allQuestions.add(new Question("A number when divided by 296 leaves 75 as remainder. When the same number is divided by 37, the remainder will be:", Arrays.asList("1", "2", "8", "11"), 0, Arrays.asList("Number = 296k + 75. 296 is divisible by 37."), "Remainder = 75 mod 37 = 1.", "Quantitative"));
            allQuestions.add(new Question("What is the smallest prime number?", Arrays.asList("0", "1", "2", "3"), 2, Arrays.asList("Prime numbers are natural numbers greater than 1."), "2 is the only even prime and the smallest prime.", "Quantitative"));
            allQuestions.add(new Question("The sum of first 20 natural numbers is:", Arrays.asList("190", "200", "210", "220"), 2, Arrays.asList("Sum = n(n+1)/2 = 20*21/2."), "Sum = 210.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("HCF & LCM")) {
            allQuestions.add(new Question("What is the least number which when divided by 5, 6, 7 and 8 leaves a remainder 3, but when divided by 9 leaves no remainder?", Arrays.asList("1683", "1677", "2523", "3363"), 0, Arrays.asList("LCM(5,6,7,8) = 840."), "840k + 3 must be divisible by 9. For k=2, 1683 is divisible by 9.", "Quantitative"));
            allQuestions.add(new Question("The H.C.F. of two numbers is 11 and their L.C.M. is 7700. If one of the numbers is 275, then the other is:", Arrays.asList("279", "283", "308", "318"), 2, Arrays.asList("HCF * LCM = Product of two numbers."), "11 * 7700 = 275 * x => x = (11 * 7700) / 275 = 308.", "Quantitative"));
            allQuestions.add(new Question("The L.C.M. of two numbers is 48. The numbers are in the ratio 2 : 3. Then sum of the number is:", Arrays.asList("28", "32", "40", "64"), 2, Arrays.asList("Let numbers be 2x, 3x. LCM = 6x."), "6x = 48 => x = 8. Numbers are 16, 24. Sum = 40.", "Quantitative"));
            allQuestions.add(new Question("The H.C.F. of 2/3, 8/9, 64/81 and 10/27 is:", Arrays.asList("2/81", "8/81", "2/3", "10/3"), 0, Arrays.asList("HCF of fractions = HCF(numerators) / LCM(denominators)."), "HCF(2,8,64,10) = 2. LCM(3,9,81,27) = 81. Ans: 2/81.", "Quantitative"));
            allQuestions.add(new Question("The product of two numbers is 2025 and their H.C.F. is 15. Their L.C.M. is:", Arrays.asList("135", "150", "165", "180"), 0, Arrays.asList("HCF * LCM = Product."), "LCM = 2025 / 15 = 135.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Profit & Loss")) {
            allQuestions.add(new Question("By selling a watch for $144, a man loses 10%. At what price should he sell it to gain 10%?", Arrays.asList("$158.40", "$172.80", "$176", "$192"), 2, Arrays.asList("90% of CP = 144."), "CP = 160. SP for 10% gain = 1.1 * 160 = 176.", "Quantitative"));
            allQuestions.add(new Question("A shopkeeper sells an item at a profit of 20%. If he bought it for $100, what is the selling price?", Arrays.asList("$110", "$120", "$125", "$150"), 1, Arrays.asList("SP = CP + Profit."), "SP = 100 + 20% of 100 = 120.", "Quantitative"));
            allQuestions.add(new Question("The cost price of 20 articles is the same as the selling price of x articles. If the profit is 25%, then the value of x is:", Arrays.asList("15", "16", "18", "25"), 1, Arrays.asList("CP*20 = SP*x. Profit = (CP/SP - 1) is wrong here. Let CP=1. Total CP=20. SP=1.25. Articles x = 20/1.25."), "x = 16.", "Quantitative"));
            allQuestions.add(new Question("A man buys a cycle for $1400 and sells it at a loss of 15%. What is the selling price of the cycle?", Arrays.asList("$1090", "$1160", "$1190", "$1202"), 2, Arrays.asList("SP = 85% of 1400."), "SP = 0.85 * 1400 = 1190.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Time & Work")) {
            allQuestions.add(new Question("A can do a work in 15 days and B in 20 days. If they work on it together for 4 days, then the fraction of the work that is left is:", Arrays.asList("1/4", "1/10", "7/15", "8/15"), 3, Arrays.asList("A's 1 day = 1/15, B's 1 day = 1/20."), "Combined 1 day = 7/60. 4 days = 28/60 = 7/15. Left = 1 - 7/15 = 8/15.", "Quantitative"));
            allQuestions.add(new Question("A can finish a work in 18 days and B can do the same work in half the time taken by A. Then, working together, what part of the same work they can finish in a day?", Arrays.asList("1/6", "1/9", "2/5", "2/7"), 0, Arrays.asList("A=18, B=9."), "1/18 + 1/9 = 3/18 = 1/6.", "Quantitative"));
            allQuestions.add(new Question("A and B together can do a piece of work in 8 days. If A alone can do the same work in 12 days, then B alone can do the same work in:", Arrays.asList("20 days", "24 days", "28 days", "30 days"), 1, Arrays.asList("1/B = 1/8 - 1/12 = 1/24."), "B takes 24 days.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Ages")) {
            allQuestions.add(new Question("The ratio of ages of A and B is 3:4. The sum of their ages is 28. What is A's age?", Arrays.asList("12", "14", "16", "18"), 0, Arrays.asList("3x + 4x = 28."), "7x = 28, x = 4. A = 3*4 = 12.", "Quantitative"));
            allQuestions.add(new Question("A is 3 years older than B and 3 years younger than C, while B and D are twins. How many years older is C than D?", Arrays.asList("2", "3", "6", "9"), 2, Arrays.asList("C = A+3, A = B+3, B = D."), "C = (B+3)+3 = B+6 = D+6. So 6 years.", "Quantitative"));
            allQuestions.add(new Question("Present ages of X and Y are in the ratio 5 : 6 respectively. Seven years hence this ratio will become 6 : 7 respectively. What is X's present age?", Arrays.asList("35 years", "42 years", "49 years", "None"), 0, Arrays.asList("(5x+7)/(6x+7) = 6/7."), "35x + 49 = 36x + 42 => x = 7. X = 5*7 = 35.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Percentages")) {
            allQuestions.add(new Question("If 20% of a = b, then b% of 20 is the same as:", Arrays.asList("4% of a", "5% of a", "20% of a", "None"), 0, Arrays.asList("b = 0.2a. b% of 20 = (0.2a/100)*20."), "4a/100 = 4% of a.", "Quantitative"));
            allQuestions.add(new Question("A fruit seller had some apples. He sells 40% apples and still has 420 apples. Originally, he had:", Arrays.asList("588", "600", "672", "700"), 3, Arrays.asList("Remaining 60% = 420."), "Total = 420/0.6 = 700.", "Quantitative"));
            allQuestions.add(new Question("If 75% of a number is added to 75, then the result is the number itself. The number is:", Arrays.asList("50", "60", "300", "400"), 2, Arrays.asList("0.75x + 75 = x => 0.25x = 75."), "x = 75 / 0.25 = 300.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Simple Interest")) {
            allQuestions.add(new Question("Find the simple interest on $5000 at 10% per annum for 2 years.", Arrays.asList("$500", "$1000", "$1200", "$1500"), 1, Arrays.asList("SI = (P * R * T) / 100."), "SI = (5000 * 10 * 2) / 100 = 1000.", "Quantitative"));
            allQuestions.add(new Question("At what rate of simple interest will a sum of money double itself in 10 years?", Arrays.asList("5%", "8%", "10%", "12%"), 2, Arrays.asList("Interest = Principal. T = 10."), "P = (P * R * 10) / 100 => 1 = R/10 => R = 10%.", "Quantitative"));
            allQuestions.add(new Question("A sum of $12,500 amounts to $15,500 in 4 years at the rate of simple interest. What is the rate of interest?", Arrays.asList("3%", "4%", "5%", "6%"), 3, Arrays.asList("SI = 15500 - 12500 = 3000. SI = (P*R*T)/100."), "3000 = (12500 * R * 4) / 100 => 3000 = 500R => R = 6%.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Time & Distance")) {
            allQuestions.add(new Question("A train 240 m long passes a pole in 24 seconds. How long will it take to pass a platform 650 m long?", Arrays.asList("65 sec", "89 sec", "100 sec", "150 sec"), 1, Arrays.asList("Speed = 240/24 = 10 m/s. Total distance = 240 + 650 = 890 m."), "Time = 890 / 10 = 89 seconds.", "Quantitative"));
            allQuestions.add(new Question("A person crosses a 600 m long street in 5 minutes. What is his speed in km/hr?", Arrays.asList("3.6", "7.2", "8.4", "10"), 1, Arrays.asList("Speed = 600m / 300s = 2 m/s."), "2 * (18/5) = 7.2 km/hr.", "Quantitative"));
            allQuestions.add(new Question("Excluding stops, the speed of a bus is 54 kmph and including stops, it is 45 kmph. For how many minutes does the bus stop per hour?", Arrays.asList("9", "10", "12", "20"), 1, Arrays.asList("Stoppage time = (Difference in speeds / Speed without stops) * 60."), "(9/54) * 60 = 10 minutes.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Ratio & Proportion")) {
            allQuestions.add(new Question("If A:B = 5:7 and B:C = 6:11, then A:B:C is:", Arrays.asList("30:42:77", "35:49:77", "30:49:77", "None"), 0, Arrays.asList("Multiply A:B by 6 and B:C by 7 to make B common."), "A:B = 30:42, B:C = 42:77. So A:B:C = 30:42:77.", "Quantitative"));
            allQuestions.add(new Question("Two numbers are in the ratio 3 : 5. If 9 is subtracted from each, the new numbers are in the ratio 12 : 23. The smaller number is:", Arrays.asList("27", "33", "49", "55"), 1, Arrays.asList("(3x-9)/(5x-9) = 12/23."), "69x - 207 = 60x - 108 => 9x = 99 => x = 11. Smaller = 3*11 = 33.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Averages")) {
            allQuestions.add(new Question("The average of first five multiples of 3 is:", Arrays.asList("3", "9", "12", "15"), 1, Arrays.asList("Sum = 3+6+9+12+15 = 45."), "Average = 45/5 = 9.", "Quantitative"));
            allQuestions.add(new Question("The average age of 10 students and their teacher is 15 years. If the teacher's age is excluded, the average age decreases by 1 year. The teacher's age is:", Arrays.asList("25 years", "30 years", "35 years", "40 years"), 0, Arrays.asList("Total age = 11 * 15 = 165. Total students = 10 * 14 = 140."), "Teacher's age = 165 - 140 = 25 years.", "Quantitative"));
            allQuestions.add(new Question("The average of 7 consecutive numbers is 20. The largest of these numbers is:", Arrays.asList("20", "22", "23", "24"), 2, Arrays.asList("Let numbers be x, x+1... x+6. Average is x+3."), "x+3 = 20 => x=17. Largest = 17+6 = 23.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Probability")) {
            allQuestions.add(new Question("A bag contains 6 black and 8 white balls. One ball is drawn at random. What is the probability that the ball drawn is white?", Arrays.asList("3/4", "4/7", "1/8", "3/7"), 1, Arrays.asList("Total balls = 6 + 8 = 14. White balls = 8."), "Probability = 8/14 = 4/7.", "Quantitative"));
            allQuestions.add(new Question("In a throw of a coin, the probability of getting a head is:", Arrays.asList("1", "1/2", "1/4", "0"), 1, Arrays.asList("Total outcomes {H, T} = 2. Head = 1."), "Probability = 1/2.", "Quantitative"));
        } else if (topic.equalsIgnoreCase("Permutation & Combination")) {
            allQuestions.add(new Question("In how many ways can the letters of the word 'LEADER' be arranged?", Arrays.asList("720", "360", "400", "120"), 1, Arrays.asList("Total letters = 6. 'E' is repeated twice."), "Ways = 6! / 2! = 720 / 2 = 360.", "Quantitative"));
        }

        // --- LOGICAL REASONING TOPICS ---
        else if (topic.equalsIgnoreCase("Blood Relations")) {
            allQuestions.add(new Question("If A is the brother of B; B is the sister of C; and C is the father of D, how D is related to A?", Arrays.asList("Brother", "Sister", "Nephew/Niece", "Uncle"), 2, Arrays.asList("C is brother of A. D is child of C."), "D is nephew or niece of A.", "Logical"));
            allQuestions.add(new Question("Pointing to a photograph, a man said, 'I have no brother or sister but that man's father is my father's son.' Whose photograph was it?", Arrays.asList("His own", "His son's", "His father's", "His nephew's"), 1, Arrays.asList("'My father's son' = the man himself (since no siblings)."), "So, the man in the photo's father is 'himself'. The photo is of his son.", "Logical"));
            allQuestions.add(new Question("A is B's sister. C is B's mother. D is C's father. E is D's mother. Then, how is A related to D?", Arrays.asList("Grandmother", "Grandfather", "Daughter", "Granddaughter"), 3, Arrays.asList("A is sister of B, so A is daughter of C. C is daughter of D."), "A is the granddaughter of D.", "Logical"));
            allQuestions.add(new Question("Introducing a boy, a girl said, 'He is the son of the daughter of the father of my uncle.' How is the boy related to the girl?", Arrays.asList("Brother", "Nephew", "Uncle", "Son-in-law"), 0, Arrays.asList("Father of uncle = Grandfather. Daughter of grandfather = Mother or Aunt."), "The boy is the son of her mother/aunt, making him her brother or cousin. Here, Brother fits.", "Logical"));
        } else if (topic.equalsIgnoreCase("Number Series")) {
            allQuestions.add(new Question("Look at this series: 2, 1, (1/2), (1/4), ... What number should come next?", Arrays.asList("(1/3)", "(1/8)", "(2/8)", "(1/16)"), 1, Arrays.asList("Each number is half the previous."), "(1/4) / 2 = 1/8.", "Logical"));
            allQuestions.add(new Question("Which number should come next in the series: 7, 10, 8, 11, 9, 12, ...", Arrays.asList("7", "10", "12", "13"), 1, Arrays.asList("Alternating +3, -2."), "12 - 2 = 10.", "Logical"));
            allQuestions.add(new Question("Look at this series: 36, 34, 30, 28, 24, ... What number should come next?", Arrays.asList("20", "22", "23", "26"), 1, Arrays.asList("Alternating -2, -4."), "24 - 2 = 22.", "Logical"));
            allQuestions.add(new Question("Look at this series: 22, 21, 23, 22, 24, 23, ... What number should come next?", Arrays.asList("22", "24", "25", "26"), 2, Arrays.asList("Alternating -1, +2."), "23 + 2 = 25.", "Logical"));
            allQuestions.add(new Question("Look at this series: 53, 53, 40, 40, 27, 27, ... What number should come next?", Arrays.asList("12", "14", "27", "53"), 1, Arrays.asList("Each number repeats once, then decreases by 13."), "27 - 13 = 14.", "Logical"));
        } else if (topic.equalsIgnoreCase("Letter Series")) {
            allQuestions.add(new Question("SCD, TEF, UGH, ____, WKL", Arrays.asList("CMN", "UJI", "VIJ", "IJT"), 2, Arrays.asList("First letter: S, T, U, V, W. Second and third: CD, EF, GH, IJ, KL."), "Next is VIJ.", "Logical"));
            allQuestions.add(new Question("B2CD, ____, BCD4, B5CD, BC6D", Arrays.asList("B2C2D", "BC3D", "B2C3D", "BCD7"), 1, Arrays.asList("The number moves from 2nd position to 3rd, 4th etc and increases."), "Missing term is BC3D.", "Logical"));
            allQuestions.add(new Question("FAG, GAF, HAI, IAH, ____", Arrays.asList("JAK", "HAL", "HAK", "JAI"), 0, Arrays.asList("Middle letter is always A. First/Third letters follow pattern: F,G,H,I,J and G,F,I,H,K."), "Next is JAK.", "Logical"));
        }
else if (topic.equalsIgnoreCase("Syllogism")) {
            allQuestions.add(new Question("Statements: All cups are books. All books are shirts. Conclusions: I. Some cups are not shirts. II. Some shirts are cups.", Arrays.asList("Only I follows", "Only II follows", "Both I and II follow", "Neither follows"), 1, Arrays.asList("All cups are books and all books are shirts => All cups are shirts."), "If All A are B, then Some B are A. So II follows.", "Logical"));
        } else if (topic.equalsIgnoreCase("Clock & Calendar")) {
            allQuestions.add(new Question("How many times do the hands of a clock coincide in a day?", Arrays.asList("11", "22", "24", "44"), 1, Arrays.asList("Coincide once every hour, but only 11 times in 12 hours."), "11 * 2 = 22 times in 24 hours.", "Logical"));
        } else if (topic.equalsIgnoreCase("Direction Sense")) {
            allQuestions.add(new Question("A man walks 2km North, then turns right and walks 3km, then turns left and walks 2km. How far is he from his starting point?", Arrays.asList("5km", "7km", "6km", "4km"), 0, Arrays.asList("Total displacement: North = 4km, East = 3km."), "Distance = sqrt(4^2 + 3^2) = 5km.", "Logical"));
        } else if (topic.equalsIgnoreCase("Analogy")) {
            allQuestions.add(new Question("Cup : Lip :: Bird : ?", Arrays.asList("Bush", "Grass", "Forest", "Beak"), 3, Arrays.asList("A cup is used to drink with lips."), "A bird uses its beak to eat/drink.", "Logical"));
        } else if (topic.equalsIgnoreCase("Classification")) {
            allQuestions.add(new Question("Choose the odd one out:", Arrays.asList("Snake", "Lizard", "Crocodile", "Whale"), 3, Arrays.asList("Snake, Lizard, and Crocodile are reptiles."), "Whale is a mammal.", "Logical"));
        } else if (topic.equalsIgnoreCase("Seating Arrangement")) {
            allQuestions.add(new Question("A, B, C, D and E are sitting on a bench. A is next to B, C is next to D, D is not sitting with E who is on the left end of the bench. C is on the second position from the right. A is to the right of B and E. A and C are sitting together. In which position A is sitting?", Arrays.asList("Between B and D", "Between B and C", "Between E and D", "Between C and E"), 1, Arrays.asList("Positions from left: E, B, A, C, D."), "A is between B and C.", "Logical"));
        } else if (topic.equalsIgnoreCase("Venn Diagrams")) {
            allQuestions.add(new Question("Which diagram correctly represents the relationship between: Women, Mothers, Engineers?", Arrays.asList("Two circles inside one large circle", "Three intersecting circles", "One circle inside another, and a third intersecting both", "None"), 2, Arrays.asList("All Mothers are Women. Some Mothers/Women are Engineers."), "One circle (Mothers) inside another (Women), and a third (Engineers) intersecting both.", "Logical"));
        } else if (topic.equalsIgnoreCase("Dice & Cubes")) {
            allQuestions.add(new Question("A dice is thrown. What is the probability of getting an even number?", Arrays.asList("1/2", "1/3", "1/6", "2/3"), 0, Arrays.asList("Even numbers on a dice: 2, 4, 6."), "3/6 = 1/2.", "Logical"));
        } else if (topic.equalsIgnoreCase("Coding-Decoding")) {
            allQuestions.add(new Question("In a certain code, MONKEY is written as XDJMNL. How is TIGER written in that code?", Arrays.asList("QDFHS", "SDFHS", "SHFDQ", "UJHFS"), 0, Arrays.asList("Reverse the word and subtract 1 from each letter."), "Y-1=X, E-1=D, K-1=J... R-1=Q, E-1=D, G-1=F, I-1=H, T-1=S. Result: QDFHS.", "Logical"));
        }

        // --- VERBAL ABILITY TOPICS ---
        else if (topic.equalsIgnoreCase("Synonyms")) {
            allQuestions.add(new Question("Synonym of CANDID is:", Arrays.asList("Frank", "Diplomatic", "Hypocritical", "Vague"), 0, Arrays.asList("Candid means truthful and straightforward."), "Frank is a synonym.", "Verbal"));
            allQuestions.add(new Question("Synonym of 'DEARTH' is:", Arrays.asList("Scarcity", "Familiarity", "Closeness", "Relation"), 0, Arrays.asList("Dearth means a lack of something."), "Scarcity is the synonym.", "Verbal"));
        } else if (topic.equalsIgnoreCase("Antonyms")) {
            allQuestions.add(new Question("Choose the word most nearly opposite in meaning to: ABANDON", Arrays.asList("Forsake", "Keep", "Discard", "Relinquish"), 1, Arrays.asList("Abandon means to leave completely."), "Keep is the opposite.", "Verbal"));
            allQuestions.add(new Question("Antonym of 'ENORMOUS' is:", Arrays.asList("Soft", "Average", "Tiny", "Weak"), 2, Arrays.asList("Enormous means huge."), "Tiny is the opposite.", "Verbal"));
        } else if (topic.equalsIgnoreCase("Idioms")) {
            allQuestions.add(new Question("To hit the nail on the head means:", Arrays.asList("To do the right thing", "To destroy", "To teach a lesson", "To work hard"), 0, Arrays.asList("Common English idiom."), "To do or say exactly the right thing.", "Verbal"));
        } else if (topic.equalsIgnoreCase("Reading Comprehension")) {
            allQuestions.add(new Question("In a world of fast-paced technology, reading remains a vital skill. It broadens the mind. What does reading do?", Arrays.asList("Limits thinking", "Broadens the mind", "Is unnecessary", "Wastes time"), 1, Arrays.asList("Directly stated in the text."), "The text says 'It broadens the mind'.", "Verbal"));
        } else if (topic.equalsIgnoreCase("Fill in blanks")) {
            allQuestions.add(new Question("The teacher ___ the students to study hard.", Arrays.asList("advised", "advise", "advising", "was advise"), 0, Arrays.asList("Past tense or recommendation context."), "The correct form is 'advised'.", "Verbal"));
        }

        // --- FALLBACK OR BROAD CATEGORY ---
        if (allQuestions.isEmpty()) {
            // If it's a broad category instead of a specific topic
            if (topic.contains("Quantitative")) {
                allQuestions.addAll(sampleQuestions("Number System"));
                allQuestions.addAll(sampleQuestions("HCF & LCM"));
                allQuestions.addAll(sampleQuestions("Profit & Loss"));
                allQuestions.addAll(sampleQuestions("Time & Work"));
                allQuestions.addAll(sampleQuestions("Ages"));
                allQuestions.addAll(sampleQuestions("Percentages"));
                allQuestions.addAll(sampleQuestions("Simple Interest"));
                allQuestions.addAll(sampleQuestions("Time & Distance"));
                allQuestions.addAll(sampleQuestions("Ratio & Proportion"));
                allQuestions.addAll(sampleQuestions("Averages"));
                allQuestions.addAll(sampleQuestions("Probability"));
                allQuestions.addAll(sampleQuestions("Permutation & Combination"));
            } else if (topic.contains("Logical")) {
                allQuestions.addAll(sampleQuestions("Blood Relations"));
                allQuestions.addAll(sampleQuestions("Number Series"));
                allQuestions.addAll(sampleQuestions("Letter Series"));
                allQuestions.addAll(sampleQuestions("Syllogism"));
                allQuestions.addAll(sampleQuestions("Clock & Calendar"));
                allQuestions.addAll(sampleQuestions("Direction Sense"));
                allQuestions.addAll(sampleQuestions("Analogy"));
                allQuestions.addAll(sampleQuestions("Classification"));
                allQuestions.addAll(sampleQuestions("Seating Arrangement"));
                allQuestions.addAll(sampleQuestions("Venn Diagrams"));
                allQuestions.addAll(sampleQuestions("Dice & Cubes"));
                allQuestions.addAll(sampleQuestions("Coding-Decoding"));
            } else if (topic.contains("Verbal")) {
                allQuestions.addAll(sampleQuestions("Synonyms"));
                allQuestions.addAll(sampleQuestions("Antonyms"));
                allQuestions.addAll(sampleQuestions("Idioms"));
                allQuestions.addAll(sampleQuestions("Reading Comprehension"));
                allQuestions.addAll(sampleQuestions("Fill in blanks"));
            }
            
            if (allQuestions.isEmpty()) {
                // Absolute fallback
                allQuestions.add(new Question("Sample Question for " + topic, Arrays.asList("A", "B", "C", "D"), 0, Arrays.asList("Explanation step 1"), "Final Answer Explanation"));
            }
        }

        Collections.shuffle(allQuestions);
        return allQuestions;
    }
}
