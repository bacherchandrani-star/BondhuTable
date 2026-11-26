
package com.bondhubazar.table.bondhutable;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.appinventor.components.annotations.DesignerComponent;
import com.google.appinventor.components.annotations.SimpleEvent;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.common.ComponentCategory;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.AndroidViewComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;
import com.google.appinventor.components.runtime.Form;
import com.google.appinventor.components.runtime.util.YailList;

import java.util.ArrayList;

@DesignerComponent(
        version = 2,
        description = "Bondhu Bazar Table Extension V2",
        category = ComponentCategory.EXTENSION,
        nonVisible = true,
        iconName = "images/extension.png"
)

public class BondhuTable extends AndroidNonvisibleComponent {

    private final Activity activity;

    // মূল Table Layout
    private LinearLayout tableLayout;

    // Header Layout
    private LinearLayout headerLayout;

    // Scroll Layout
    private HorizontalScrollView horizontalScroll;

    private ScrollView verticalScroll;

    // Table-এর Header
    private final ArrayList<String> headers =
            new ArrayList<>();

    // Table-এর সব Row
    private final ArrayList<ArrayList<String>> rows =
            new ArrayList<>();

    // প্রতিটি Column-এর Width
    private final ArrayList<Integer> columnWidths =
            new ArrayList<>();

    // Header এবং Cell-এর View
    private final ArrayList<ArrayList<TextView>> cellViews =
            new ArrayList<>();

    // Header View
    private final ArrayList<TextView> headerViews =
            new ArrayList<>();

    // Default Settings
    private int textSize = 14;

    private int headerColor = Color.rgb(20, 100, 65);

    private int headerTextColor = Color.WHITE;

    private int cellColor = Color.WHITE;

    private int cellTextColor = Color.BLACK;

    private int borderColor = Color.LTGRAY;

    private int selectedRow = -1;

    private int pendingDeleteRow = -1;

    private int defaultColumnWidth = 120;

    private boolean confirmDelete = true;

    public BondhuTable(ComponentContainer container) {
        super(container.$form());
        activity = container.$context();
    }

    // DP থেকে Pixel
    private int dp(int value) {
        return (int) (value * activity.getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    // ==============================
    // ১. Table তৈরি
    // ==============================

    @SimpleFunction(description = "Table তৈরি করবে")
    public void CreateTable(
            AndroidViewComponent arrangement,
            YailList headerList) {

        try {

            RemoveTable();

            if (!(arrangement.getView() instanceof ViewGroup)) {
                ErrorOccurred("Arrangement অবশ্যই Layout হতে হবে");
                return;
            }

            headers.clear();
            rows.clear();
            columnWidths.clear();
            cellViews.clear();
            headerViews.clear();

            String[] headerArray = headerList.toStringArray();

            for (String header : headerArray) {

                headers.add(header);

                columnWidths.add(defaultColumnWidth);
            }

            if (headers.size() == 0) {
                ErrorOccurred("Header পাওয়া যায়নি");
                return;
            }

            // Vertical Scroll
            verticalScroll = new ScrollView(activity);

            verticalScroll.setFillViewport(false);

            // Horizontal Scroll
            horizontalScroll = new HorizontalScrollView(activity);

            horizontalScroll.setFillViewport(false);

            horizontalScroll.setHorizontalScrollBarEnabled(true);

            // Main Table Layout
            tableLayout = new LinearLayout(activity);

            tableLayout.setOrientation(LinearLayout.VERTICAL);

            // Header Layout
            headerLayout = new LinearLayout(activity);

            headerLayout.setOrientation(LinearLayout.HORIZONTAL);

            // Header তৈরি
            for (int i = 0; i < headers.size(); i++) {

                TextView headerView = createCell(
                        headers.get(i),
                        headerColor,
                        headerTextColor,
                        true,
                        columnWidths.get(i)
                );

                headerLayout.addView(headerView);

                headerViews.add(headerView);
            }

            tableLayout.addView(headerLayout);

            horizontalScroll.addView(tableLayout);

            verticalScroll.addView(horizontalScroll);

            ViewGroup parent =
                    (ViewGroup) arrangement.getView();

            parent.addView(
                    verticalScroll,
                    new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    )
            );

            TableCreated();

        } catch (Exception e) {

            ErrorOccurred(e.toString());
        }
    }

    // ==============================
    // ২. Cell তৈরি
    // ==============================

    private TextView createCell(
            String text,
            int backgroundColor,
            int textColor,
            boolean bold,
            int width) {

        TextView cell = new TextView(activity);

        cell.setText(text);

        cell.setTextSize(textSize);

        cell.setTextColor(textColor);

        cell.setGravity(Gravity.CENTER);

        cell.setPadding(
                dp(8), dp(10), dp(8), dp(10)
        );

        if (bold) {
            cell.setTypeface(null, Typeface.BOLD);
        }

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(backgroundColor);

        background.setStroke(dp(1), borderColor);

        cell.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(width),
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cell.setLayoutParams(params);

        return cell;
    }

    // ==============================
    // ৩. নতুন Row যোগ
    // ==============================

    @SimpleFunction(description = "নতুন Row যোগ করবে")
    public void AddRow(YailList values) {

        if (tableLayout == null) {
            ErrorOccurred("আগে CreateTable করতে হবে");
            return;
        }

        String[] valueArray = values.toStringArray();

        if (valueArray.length != headers.size()) {
            ErrorOccurred("Column এবং Value সংখ্যা সমান নয়");
            return;
        }

        ArrayList<String> newRow = new ArrayList<>();

        LinearLayout rowLayout = new LinearLayout(activity);

        rowLayout.setOrientation(LinearLayout.HORIZONTAL);

        ArrayList<TextView> rowCells = new ArrayList<>();

        int rowIndex = rows.size();

        for (int i = 0; i < valueArray.length; i++) {

            newRow.add(valueArray[i]);

            final int columnIndex = i;

            final int clickedRow = rowIndex;

            TextView cell = createCell(
                    valueArray[i],
                    cellColor,
                    cellTextColor,
                    false,
                    columnWidths.get(i)
            );

            rowCells.add(cell);

            rowLayout.addView(cell);

            cell.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View view) {

                    CellClicked(
                            clickedRow,
                            columnIndex,
                            getCell(clickedRow, columnIndex)
                    );
                }
            });
        }

        rows.add(newRow);

        cellViews.add(rowCells);

        // Row Click
        rowLayout.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                selectedRow = clickedRow;

                RowClicked(clickedRow);
            }
        });

        tableLayout.addView(rowLayout);

        RowAdded(rowIndex);
    }

    // ==============================
    // ৪. Cell-এর Value পাওয়া
    // ==============================

    @SimpleFunction(description = "Cell-এর Value দেবে")
    public String getCell(int rowIndex, int columnIndex) {

        if (!validCell(rowIndex, columnIndex)) {
            return "";
        }

        return rows.get(rowIndex).get(columnIndex);
    }

    // ==============================
    // ৫. Cell Edit
    // ==============================

    @SimpleFunction(description = "Cell-এর Value পরিবর্তন করবে")
    public void SetCell(
            int rowIndex,
            int columnIndex,
            String newValue) {

        if (!validCell(rowIndex, columnIndex)) {
            ErrorOccurred("Invalid Row অথবা Column");
            return;
        }

        rows.get(rowIndex).set(columnIndex, newValue);

        cellViews.get(rowIndex)
                .get(columnIndex)
                .setText(newValue);

        CellUpdated(rowIndex, columnIndex, newValue);
    }

    // ==============================
    // ৬. Row Edit
    // ==============================

    @SimpleFunction(description = "সম্পূর্ণ Row Edit করবে")
    public void EditRow(int rowIndex, YailList values) {

        if (rowIndex < 0 || rowIndex >= rows.size()) {
            ErrorOccurred("Invalid Row");
            return;
        }

        String[] valueArray = values.toStringArray();

        if (valueArray.length != headers.size()) {
            ErrorOccurred("Column সংখ্যা মিলছে না");
            return;
        }

        for (int i = 0; i < valueArray.length; i++) {

            SetCell(rowIndex, i, valueArray[i]);
        }

        RowEdited(rowIndex);
    }

    // ==============================
    // ৭. Row Delete
    // ==============================

    @SimpleFunction(description = "Row Delete করবে")
    public void RemoveRow(int rowIndex) {

        if (rowIndex < 0 || rowIndex >= rows.size()) {
            ErrorOccurred("Invalid Row");
            return;
        }

        if (confirmDelete) {

            pendingDeleteRow = rowIndex;

            ShowDeleteDialog(rowIndex);

        } else {

            DeleteRowNow(rowIndex);
        }
    }

    // ==============================
    // ৮. Delete Confirmation Dialog
    // ==============================

    private void ShowDeleteDialog(final int rowIndex) {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(activity);

        builder.setTitle("Delete Row");

        builder.setMessage(
                "তুমি কি এই Row Delete করতে চাও?"
        );

        builder.setPositiveButton(
                "Delete",
                (dialog, which) -> {

                    DeleteRowNow(rowIndex);
                }
        );

        builder.setNegativeButton(
                "Cancel",
                (dialog, which) -> {

                    pendingDeleteRow = -1;

                    DeleteCancelled(rowIndex);
                }
        );

        builder.show();
    }

    // ==============================
    // ৯. নিশ্চিতভাবে Row Delete
    // ==============================

    @SimpleFunction(description = "Confirmation ছাড়া Row Delete করবে")
    public void ConfirmDeleteRow(int rowIndex) {

        DeleteRowNow(rowIndex);
    }

    private void DeleteRowNow(int rowIndex) {

        if (rowIndex < 0 || rowIndex >= rows.size()) {
            return;
        }

        // Header বাদ দিয়ে Row-এর View Index
        int viewIndex = rowIndex + 1;

        tableLayout.removeViewAt(viewIndex);

        rows.remove(rowIndex);

        cellViews.remove(rowIndex);

        // পরবর্তী Row-গুলোর Index নতুন করে বসানো
        RefreshRowListeners();

        pendingDeleteRow = -1;

        selectedRow = -1;

        RowRemoved(rowIndex);
    }

    // ==============================
    // ১০. Row Listener Refresh
    // ==============================

    private void RefreshRowListeners() {

        for (int i = 0; i < rows.size(); i++) {

            final int index = i;

            View rowView = tableLayout.getChildAt(i + 1);

            rowView.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View view) {

                    selectedRow = index;

                    RowClicked(index);
                }
            });

            LinearLayout rowLayout = (LinearLayout) rowView;

            for (int j = 0; j < rowLayout.getChildCount(); j++) {

                final int column = j;

                TextView cell = (TextView) rowLayout.getChildAt(j);

                cell.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        CellClicked(
                                index,
                                column,
                                getCell(index, column)
                        );
                    }
                });
            }
        }
    }

    // ==============================
    // ১১. Column Width পরিবর্তন
    // ==============================

    @SimpleFunction(description = "Column-এর Width পরিবর্তন করবে")
    public void SetColumnWidth(int columnIndex, int width) {

        if (columnIndex < 0 || columnIndex >= headers.size()) {
            ErrorOccurred("Invalid Column");
            return;
        }

        if (width < 30) {
            ErrorOccurred("Width কমপক্ষে 30 dp হতে হবে");
            return;
        }

        columnWidths.set(columnIndex, width);

        headerViews.get(columnIndex).getLayoutParams().width =
                dp(width);

        headerViews.get(columnIndex).requestLayout();

        for (int i = 0; i < cellViews.size(); i++) {

            TextView cell =
                    cellViews.get(i).get(columnIndex);

            cell.getLayoutParams().width = dp(width);

            cell.requestLayout();
        }

        ColumnWidthChanged(columnIndex, width);
    }

    // ==============================
    // ১২. Header Color
    // ==============================

    @SimpleFunction(description = "Header-এর Background Color")
    public void SetHeaderColor(int color) {

        headerColor = color;

        for (TextView header : headerViews) {

            GradientDrawable background =
                    new GradientDrawable();

            background.setColor(headerColor);

            background.setStroke(dp(1), borderColor);

            header.setBackground(background);
        }
    }

    // ==============================
    // ১৩. Header Text Color
    // ==============================

    @SimpleFunction(description = "Header Text Color")
    public void SetHeaderTextColor(int color) {

        headerTextColor = color;

        for (TextView header : headerViews) {
            header.setTextColor(color);
        }
    }

    // ==============================
    // ১৪. Cell Color
    // ==============================

    @SimpleFunction(description = "সব Cell-এর Background Color")
    public void SetCellColor(int color) {

        cellColor = color;

        for (ArrayList<TextView> row : cellViews) {

            for (TextView cell : row) {

                SetCellBackground(cell, color);
            }
        }
    }

    // ==============================
    // ১৫. নির্দিষ্ট Cell-এর Color
    // ==============================

    @SimpleFunction(description = "নির্দিষ্ট Cell-এর Color")
    public void SetCellBackgroundColor(
            int rowIndex,
            int columnIndex,
            int color) {

        if (!validCell(rowIndex, columnIndex)) {
            ErrorOccurred("Invalid Cell");
            return;
        }

        SetCellBackground(
                cellViews.get(rowIndex).get(columnIndex),
                color
        );
    }

    private void SetCellBackground(TextView cell, int color) {

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(color);

        background.setStroke(dp(1), borderColor);

        cell.setBackground(background);
    }

    // ==============================
    // ১৬. নির্দিষ্ট Cell-এর Text Color
    // ==============================

    @SimpleFunction(description = "নির্দিষ্ট Cell-এর Text Color")
    public void SetCellTextColor(
            int rowIndex,
            int columnIndex,
            int color) {

        if (!validCell(rowIndex, columnIndex)) {
            return;
        }

        cellViews.get(rowIndex)
                .get(columnIndex)
                .setTextColor(color);
    }

    // ==============================
    // ১৭. Text Size
    // ==============================

    @SimpleFunction(description = "Text Size পরিবর্তন করবে")
    public void SetTextSize(int size) {

        if (size < 8) {
            return;
        }

        textSize = size;

        for (TextView header : headerViews) {
            header.setTextSize(size);
        }

        for (ArrayList<TextView> row : cellViews) {

            for (TextView cell : row) {
                cell.setTextSize(size);
            }
        }
    }

    // ==============================
    // ১৮. Border Color
    // ==============================

    @SimpleFunction(description = "Table Border Color")
    public void SetBorderColor(int color) {

        borderColor = color;

        // Header Refresh
        for (TextView header : headerViews) {

            SetBorder(header);
        }

        // Cell Refresh
        for (ArrayList<TextView> row : cellViews) {

            for (TextView cell : row) {

                SetBorder(cell);
            }
        }
    }

    private void SetBorder(TextView view) {

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(Color.TRANSPARENT);

        background.setStroke(dp(1), borderColor);

        view.setBackground(background);
    }

    // ==============================
    // ১৯. Row সংখ্যা
    // ==============================

    @SimpleFunction(description = "মোট Row সংখ্যা")
    public int GetRowCount() {
        return rows.size();
    }

    // ==============================
    // ২০. Column সংখ্যা
    // ==============================

    @SimpleFunction(description = "মোট Column সংখ্যা")
    public int GetColumnCount() {
        return headers.size();
    }

    // ==============================
    // ২১. Selected Row
    // ==============================

    @SimpleFunction(description = "Selected Row Number")
    public int GetSelectedRow() {
        return selectedRow;
    }

    // ==============================
    // ২২. Delete Confirmation চালু/বন্ধ
    // ==============================

    @SimpleFunction(description = "Delete Confirmation চালু বা বন্ধ")
    public void SetDeleteConfirmation(boolean enabled) {
        confirmDelete = enabled;
    }

    // ==============================
    // ২৩. সব Row মুছে ফেলা
    // ==============================

    @SimpleFunction(description = "সব Row মুছে ফেলবে")
    public void ClearRows() {

        if (tableLayout == null) {
            return;
        }

        while (tableLayout.getChildCount() > 1) {

            tableLayout.removeViewAt(1);
        }

        rows.clear();

        cellViews.clear();

        selectedRow = -1;

        pendingDeleteRow = -1;

        TableCleared();
    }

    // ==============================
    // ২৪. Cell Validation
    // ==============================

    private boolean validCell(int row, int column) {

        return row >= 0 &&
                row < rows.size() &&
                column >= 0 &&
                column < headers.size();
    }

    // ==============================
    // ২৫. Table Remove
    // ==============================

    @SimpleFunction(description = "সম্পূর্ণ Table Remove")
    public void RemoveTable() {

        if (verticalScroll != null) {

            ViewGroup parent =
                    (ViewGroup) verticalScroll.getParent();

            if (parent != null) {
                parent.removeView(verticalScroll);
            }
        }

        tableLayout = null;

        headerLayout = null;

        horizontalScroll = null;

        verticalScroll = null;

        headers.clear();

        rows.clear();

        columnWidths.clear();

        cellViews.clear();

        headerViews.clear();

        selectedRow = -1;

        TableRemoved();
    }

    // ==============================
    // ২৬. Events
    // ==============================

    @SimpleEvent(description = "Table তৈরি হলে")
    public void TableCreated() {
        EventDispatcher.dispatchEvent(this, "TableCreated");
    }

    @SimpleEvent(description = "Row যোগ হলে")
    public void RowAdded(int rowIndex) {
        EventDispatcher.dispatchEvent(this, "RowAdded", rowIndex);
    }

    @SimpleEvent(description = "Row Click হলে")
    public void RowClicked(int rowIndex) {
        EventDispatcher.dispatchEvent(this, "RowClicked", rowIndex);
    }

    @SimpleEvent(description = "Cell Click হলে")
    public void CellClicked(int rowIndex, int columnIndex, String value) {
        EventDispatcher.dispatchEvent(
                this, "CellClicked", rowIndex, columnIndex, value
        );
    }

    @SimpleEvent(description = "Cell Update হলে")
    public void CellUpdated(int rowIndex, int columnIndex, String value) {
        EventDispatcher.dispatchEvent(
                this, "CellUpdated", rowIndex, columnIndex, value
        );
    }

    @SimpleEvent(description = "Row Edit হলে")
    public void RowEdited(int rowIndex) {
        EventDispatcher.dispatchEvent(this, "RowEdited", rowIndex);
    }

    @SimpleEvent(description = "Row Delete হলে")
    public void RowRemoved(int rowIndex) {
        EventDispatcher.dispatchEvent(this, "RowRemoved", rowIndex);
    }

    @SimpleEvent(description = "Delete Cancel হলে")
    public void DeleteCancelled(int rowIndex) {
        EventDispatcher.dispatchEvent(this, "DeleteCancelled", rowIndex);
    }

    @SimpleEvent(description = "Column Width পরিবর্তন হলে")
    public void ColumnWidthChanged(int columnIndex, int width) {
        EventDispatcher.dispatchEvent(
                this, "ColumnWidthChanged", columnIndex, width
        );
    }

    @SimpleEvent(description = "সব Row মুছে গেলে")
    public void TableCleared() {
        EventDispatcher.dispatchEvent(this, "TableCleared");
    }

    @SimpleEvent(description = "Table Remove হলে")
    public void TableRemoved() {
        EventDispatcher.dispatchEvent(this, "TableRemoved");
    }

    @SimpleEvent(description = "Error হলে")
    public void ErrorOccurred(String message) {
        EventDispatcher.dispatchEvent(this, "ErrorOccurred", message);
    }
}
