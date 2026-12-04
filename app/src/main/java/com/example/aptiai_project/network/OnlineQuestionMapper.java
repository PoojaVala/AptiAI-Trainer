package com.example.aptiai_project.network;

import android.text.Html;

import com.example.aptiai_project.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OnlineQuestionMapper {

    public static List<Question> toQuestions(List<TriviaModels.TriviaResult> results) {
        List<Question> out = new ArrayList<>();
        if (results == null) return out;

        for (TriviaModels.TriviaResult r : results) {
            String prompt = decode(r.question);
            List<String> options = new ArrayList<>();
            if (r.incorrectAnswers != null) {
                for (String s : r.incorrectAnswers) options.add(decode(s));
            }
            String correct = decode(r.correctAnswer);
            options.add(correct);
            Collections.shuffle(options);
            int correctIndex = options.indexOf(correct);

            // For online random questions we don't have step-by-step hints.
            out.add(new Question(prompt, options, correctIndex, new ArrayList<>(), "The correct answer is " + correct));
        }
        return out;
    }

    private static String decode(String s) {
        if (s == null) return "";
        return Html.fromHtml(s, Html.FROM_HTML_MODE_LEGACY).toString();
    }
}

