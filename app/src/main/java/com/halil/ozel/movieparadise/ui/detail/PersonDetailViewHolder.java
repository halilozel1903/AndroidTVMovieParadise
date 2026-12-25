package com.halil.ozel.movieparadise.ui.detail;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.models.Person;
import com.halil.ozel.movieparadise.ui.common.MediaText;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PersonDetailViewHolder extends Presenter.ViewHolder {

    private final TextView nameTv;
    private final TextView birthTv;
    private final TextView bioTv;

    public PersonDetailViewHolder(View view) {
        super(view);
        nameTv = view.findViewById(R.id.person_name);
        birthTv = view.findViewById(R.id.person_birth);
        bioTv = view.findViewById(R.id.person_bio);
    }

    public void bind(Person person) {
        if (person == null) {
            return;
        }
        nameTv.setText(person.getName());
        MediaText.setTextOrGone(birthTv, lifeSummary(person, Locale.getDefault()));
        MediaText.setTextOrGone(bioTv, person.getBiography());
    }

    /** For example "July 3, 1962 • Syracuse, New York, USA"; deceased people get both dates. */
    static String lifeSummary(Person person, Locale locale) {
        StringBuilder summary = new StringBuilder();
        if (person.getBirthday() != null) {
            summary.append(formatDate(person.getBirthday(), locale));
        }
        if (person.getDeathday() != null) {
            summary.append(summary.length() > 0 ? " – " : "").append(formatDate(person.getDeathday(), locale));
        }
        if (MediaText.hasText(person.getPlaceOfBirth())) {
            if (summary.length() > 0) {
                summary.append(" • ");
            }
            summary.append(person.getPlaceOfBirth());
        }
        return summary.toString();
    }

    /** Falls back to the raw text for partial dates. */
    private static String formatDate(@Nullable String isoDate, Locale locale) {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(isoDate);
            return date == null ? isoDate : DateFormat.getDateInstance(DateFormat.LONG, locale).format(date);
        } catch (ParseException e) {
            return isoDate;
        }
    }
}
