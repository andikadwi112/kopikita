package com.example.kopikita.fragment;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.widget.DatePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.kopikita.OrderActivity;

import java.util.Calendar;

/**
 * Date picker memakai DialogFragment (Pertemuan 5 part 2 - Pickers).
 */
public class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // Tanggal hari ini sebagai nilai awal
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(requireActivity(), this, year, month, day);
        // Tidak boleh memilih tanggal yang sudah lewat
        dialog.getDatePicker().setMinDate(calendar.getTimeInMillis() - 1000);
        return dialog;
    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        // Kirim hasil pilihan ke activity
        ((OrderActivity) requireActivity()).processDatePickerResult(year, month, dayOfMonth);
    }
}
