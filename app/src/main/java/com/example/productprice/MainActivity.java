package com.example.productprice;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.print.PageRange;
import android.print.PrintDocumentInfo;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ContentView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.opencsv.CSVReader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.print.PrintDocumentAdapter;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.print.PrintJob;

public class MainActivity extends AppCompatActivity {
    private static final int STORAGE_PERMISSION_CODE = 101;
    private boolean isExtraAdded = false; // Add this line
    private static final String TAG = "MainActivity"; // Define the TAG variable
    private Spinner spinnerCategory, spinnerProduct;
    private Spinner spinnerQuantity; // Declare the spinnerQuantity
    private Spinner spinnerPrices; // Declare the Spinner globally
    private TextView textPoint, textPrice, textPrice15, textPrice25, textPrice35, textPrice42, textPrice50, textTotalProducts;
    private Button buttonAdd;
    private LinearLayout container;
    private int serialNumber = 1;
    private Map<String, List<String[]>> categoryProductMap = new HashMap<>();
    private List<String> categories = new ArrayList<>();
    private List<String> products = new ArrayList<>();
    private int totalProductsCount = 0; // Initialize total product count
    private Context context;
    private String[] items;
    private int[] colors;
    private Button clearButton; // Declare the clearButton globally
    // Add variables for tracking total points and prices
    private double totalPoint = 0.0; // Initialize total points
    private int totalPrice = 0; // Initialize total prices
    private TextView textTotalPoint, textTotalPrice; // Add TextViews for total points and prices
    private Button buttonPrint;
    // TextViews for displaying totals

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerProduct = findViewById(R.id.spinner_product);
        spinnerQuantity = findViewById(R.id.spinner_quantity); // Initialize spinnerQuantity
        textPoint = findViewById(R.id.text_points);
        textPrice = findViewById(R.id.text_price);
        textPrice15 = findViewById(R.id.text_price_15);
        textPrice25 = findViewById(R.id.text_price_25);
        textPrice35 = findViewById(R.id.text_price_35);
        textPrice42 = findViewById(R.id.text_price_42);
        textPrice50 = findViewById(R.id.text_price_50);
        textTotalProducts = findViewById(R.id.text_total_product);
        buttonAdd = findViewById(R.id.button_add);
        clearButton = findViewById(R.id.button_clear); // Initialize the clearButton
        container = findViewById(R.id.container);
        textTotalPoint = findViewById(R.id.text_total_Point);
        textTotalPrice = findViewById(R.id.text_total_price);
        spinnerPrices = findViewById(R.id.spinner_prices); // Initialize the Spinner
        buttonPrint = findViewById(R.id.button_print);
        setupPriceSpinner(); // Setup the Price Spinner
        setupQuantitySpinner(); // Call the method to set up the quantity spinner

    // Log to verify views are found
        Log.d("MainActivity", "textTotalPoint: " + textTotalPoint);
        Log.d("MainActivity", "textTotalPrice: " + textTotalPrice);
        // Initialize colors array
        colors = new int[] {
                getResources().getColor(R.color.colorSection4),
                getResources().getColor(R.color.colorSection2),
                getResources().getColor(R.color.color3),
                getResources().getColor(R.color.color4),
                getResources().getColor(R.color.color5),
                getResources().getColor(R.color.colorSection1)
        };
        // Initialize total TextViews
        loadCSVData();
        setupCategorySpinner();

        // Check for permission
        checkPermission();
        buttonPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call printDetails method when button is clicked
                saveAndPrint();
            }

            private void checkPermissionAndPrint() {+
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) { // Android 10 and below need storage permission
                    if (!(ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)) {
                        ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
                    } else {
                        saveAndPrint(); // Permission already granted
                    }
                } else {
                    // Android 10+ doesn't need WRITE_EXTERNAL_STORAGE for app-specific storage
                    saveAndPrint();
                }
            }
            // Handle the result of permission requests

            private void saveAndPrint() {
                StringBuilder printContent = new StringBuilder();

                if (container.getChildCount() > 0) {
                    for (int i = 0; i < container.getChildCount(); i++) {
                        View productRow = container.getChildAt(i);

                        if (productRow != null) {
                            TextView productName = productRow.findViewById(R.id.text_product_name);
                            TextView quantity = productRow.findViewById(R.id.text_quantity);
                            TextView point = productRow.findViewById(R.id.text_point);
                            TextView price = productRow.findViewById(R.id.text_prices);

                            if (productName != null && quantity != null && point != null && price != null) {
                                printContent.append("Product Name: ").append(productName.getText()).append("\n");
                                printContent.append("Quantity: ").append(quantity.getText()).append("\n");
                                printContent.append("Point: ").append(point.getText()).append("\n");
                                printContent.append("Price: ").append(price.getText()).append("\n");
                                printContent.append("--------------\n");
                            }
                        }
                    }

                    // Save the file
                    File file = saveToFile(printContent.toString());

                    // Open print dialog
                    if (file != null) {
                        openPrintDialog(file);
                    }
                } else {
                    Toast.makeText(MainActivity.this, "No products to print", Toast.LENGTH_SHORT).show();
                }
            }

            private File saveToFile(String content) {
                File file = new File(getExternalFilesDir(null), "product_list.txt");

                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(content);
                    Toast.makeText(MainActivity.this, "Saved: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
                    return file;
                } catch (IOException e) {
                    Toast.makeText(MainActivity.this, "Failed to save file", Toast.LENGTH_SHORT).show();
                    Log.e("FileError", "Error writing file", e);
                    return null;
                }
            }

            private void openPrintDialog(File file) {
                // Code to open print dialog (if needed)
                Toast.makeText(MainActivity.this, "Ready to Print: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            }
        });

        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Increment total product count each time the button is clicked

                addNewRow();
                // Move the selected data to the second set below
                addNewData();
                // Clear the selected data from the first set of TextViews
                clearData();
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAllRows();
                clearAllData();
                isExtraAdded = false; // Reset the flag when clearing all data
            }
        });
    }

    private void checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                // Request permissions at runtime
                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
        } else {
            // Permission already granted
            onStoragePermissionGranted();
        }
        } else {
            onStoragePermissionGranted(); // Below Android 6, permissions are granted at install time
        }
    }


    private void onStoragePermissionGranted() {
        Toast.makeText(this, "Storage Access Granted", Toast.LENGTH_SHORT).show();
        // Now you can perform file operations
    }

    private void performFileOperations() {
        // Your code to perform file operations like writing/reading
        Toast.makeText(this, "Performing file operations", Toast.LENGTH_SHORT).show();
    }
    private void onPerformDirectAction() {
    }


    private String generateHTML(double totalPoint, int totalPrice, int totalProductsCount) {
        String o = null;
        return o;
    }


    private void setupQuantitySpinner() {
        // Populate the spinner with quantity options
        Integer[] quantityOptions = {1,2,3,4,5,6,7,8,9,10};
        ArrayAdapter<Integer> quantityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, quantityOptions);
        quantityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerQuantity.setAdapter(quantityAdapter);

        // Set the prompt text programmatically (optional if already done in XML)
        spinnerQuantity.setPrompt("Quantity");

        // Set listener for spinnerQuantity
        spinnerQuantity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                int selectedQuantity = Integer.parseInt(parentView.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Do nothing here
            }
        });
    }
    public class ColorfulSpinnerAdapter extends ArrayAdapter<String> {

        private Context context;
        private String[] items;
        private int[] colors;

        public ColorfulSpinnerAdapter(Context context, int textViewResourceId, String[] items, int[] colors) {
            super(context, textViewResourceId, items);
            this.context = context;
            this.items = items;
            this.colors = colors;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.spinner_price, parent, false);
            }
            TextView textView = (TextView) convertView.findViewById(R.id.spinner_prices);
            textView.setText(items[position]);
            textView.setTextColor(colors[position % colors.length]); // Cycle through the colors

            return convertView;
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.spinner_price, parent, false);
            }
            TextView textView = (TextView) convertView.findViewById(R.id.spinner_prices);
            textView.setText(items[position]);
            textView.setTextColor(colors[position % colors.length]); // Cycle through the colors

            return convertView;
        }
    }


    private void setupPriceSpinner() {
        // Populate the spinner with options for Price@15, Price@25, Price@35, Price@42, and Price@50
        String[] priceOptions = {"Price@Full","Price@15","Price@25","Price@35","Price@42","Price@50"};
        int[] colors = {
                ContextCompat.getColor(this, R.color.colorSection4),
                ContextCompat.getColor(this, R.color.colorSection1),
                ContextCompat.getColor(this, R.color.colorPrimaryDark),
                ContextCompat.getColor(this, R.color.color4),
                ContextCompat.getColor(this, R.color.color5),
                ContextCompat.getColor(this, R.color.color6)
        };

        ColorfulSpinnerAdapter priceAdapter = new ColorfulSpinnerAdapter(this, R.layout.spinner_price, priceOptions, colors);
        spinnerPrices.setAdapter(priceAdapter);

        // Handle the selection of the dropdown option
        spinnerPrices.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Get the selected price option
                String selectedPriceOption = parent.getItemAtPosition(position).toString();
                // Update the displayed price based on the selected option
                displayProductDetails(selectedPriceOption);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void displayProductDetails(String selectedPriceOption) {
        // Get the currently selected category and product
        String selectedCategory = spinnerCategory.getSelectedItem().toString();
        String selectedProduct = spinnerProduct.getSelectedItem().toString();

        // Retrieve the product data based on the selected category and product
        for (String[] productData : categoryProductMap.get(selectedCategory)) {
            if (productData[1].equals(selectedProduct)) {
                // Set the appropriate price based on the selected option
                String displayedPrice;
                switch (selectedPriceOption) {
                    case "Price@Full":
                        displayedPrice = productData[3];
                        break;
                    case "Price@15":
                        displayedPrice = productData[4];
                        break;
                    case "Price@25":
                        displayedPrice = productData[5];
                        break;
                    case "Price@35":
                        displayedPrice = productData[6];
                        break;
                    case "Price@42":
                        displayedPrice = productData[7];
                        break;
                    case "Price@50":
                        displayedPrice = productData[8];
                        break;
                    default:
                        displayedPrice = ""; // Handle default case
                        break;
                }
            }
        }
    }
    private static final int PERMISSION_REQUEST_CODE = 100;

    private void clearAllData() {
        try {
            // Clear header data
            spinnerCategory.setSelection(0);
            spinnerProduct.setSelection(0);
            spinnerPrices.setSelection(0);
            spinnerQuantity.setSelection(0);
            textPoint.setText("Points:");
            textPrice.setText("Prices:");
            textPrice15.setText("Price@15:");
            textPrice25.setText("Price@25:");
            textPrice35.setText("Price@35:");
            textPrice42.setText("Price@42:");
            textPrice50.setText("Price@50:");

            // Clear container (product rows)
            container.removeAllViews();
            // Reset serial number
            serialNumber = 1;
            // Reset total product count
            totalProductsCount = 0;
            textTotalProducts.setText("Total Product:0");

            // Reset total points and prices
            totalPoint = 0;
            totalPrice = 0;

            // Update the total points and prices TextViews
            textTotalPoint.setText("Total Point: " + String.format("%.2f", totalPoint));
            textTotalPrice.setText("Total Price: " + totalPrice);

            // Parse and sum the values from the XML TextViews
            TextView totalPointTextView = findViewById(R.id.text_total_Point);
            TextView totalPricesTextView = findViewById(R.id.text_total_price);

            String totalPointText = totalPointTextView.getText().toString().replaceAll("[^\\d.]", "");
            String totalPricesText = totalPricesTextView.getText().toString().replaceAll("[^\\d.]", "");

            totalPoint += Double.parseDouble(totalPointText);
            totalPrice += Integer.parseInt(totalPricesText);

            // Update the total points and prices TextViews with the sum values
            textTotalPoint.setText("Total Point: " + String.format("%.2f", totalPoint));
            textTotalPrice.setText("Total Price:" + totalPrice);
        } catch (Exception e) {
            Log.e(TAG, "Exception in clearAllData: " + e.getMessage());
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        return true;
    }

    private void loadCSVData() {
        try (CSVReader reader = new CSVReader(new InputStreamReader(getResources().openRawResource(R.raw.p_price)))) {
            String[] line;
            while ((line = reader.readNext()) != null) {
                String category = line[0];
                if (!categoryProductMap.containsKey(category)) {
                    categoryProductMap.put(category, new ArrayList<>());
                    categories.add(category);
                }
                categoryProductMap.get(category).add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupCategorySpinner() {
        CustomSpinnerAdapter categoryAdapter = new CustomSpinnerAdapter(this, R.layout.spinner_item, categories, colors);
        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = categories.get(position);
                updateProductSpinner(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void updateProductSpinner(String category) {
        products.clear();
        for (String[] productData : categoryProductMap.get(category)) {
            products.add(productData[1]);
        }

        // Use CustomSpinnerAdapter for Products spinner
        CustomSpinnerAdapter productAdapter = new CustomSpinnerAdapter(this, R.layout.spinner_item, products, colors);
        spinnerProduct.setAdapter(productAdapter);

        spinnerProduct.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedProduct = products.get(position);
                displayProductDetails(category, selectedProduct);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void displayProductDetails(String category, String product) {
        for (String[] productData : categoryProductMap.get(category)) {
            if (productData[1].equals(product)) {
                textPoint.setText("Point:"+productData[2]);
                textPrice.setText("Full Price:"+productData[3]);
                textPrice15.setText("Price@15:"+productData[4]);
                textPrice25.setText("Price@25:"+productData[5]);
                textPrice35.setText("Price@35:"+productData[6]);
                textPrice42.setText("Price@42:"+productData[7]);
                textPrice50.setText("Price@50:"+productData[8]);
                break;
            }
        }
    }

    private class CustomSpinnerAdapter extends ArrayAdapter<String> {
        private Context context;
        private List<String> items;
        private int[] colors;

        public CustomSpinnerAdapter(Context context, int resource, List<String> items, int[] colors) {
            super(context, resource, items);
            this.context = context;
            this.items = items;
            this.colors = colors;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            return createItemView(position, convertView, parent);
        }

        @Override
        public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            return createItemView(position, convertView, parent);
        }

        private View createItemView(int position, View convertView, ViewGroup parent) {
            LayoutInflater inflater = LayoutInflater.from(context);
            View view = inflater.inflate(R.layout.spinner_item, parent, false);

            TextView textView = view.findViewById(R.id.spinner_category);
            textView.setText(items.get(position));

            // Handle colors array properly to avoid NullPointerException
            if (colors != null && colors.length > 0) {
                textView.setTextColor(colors[position % colors.length]);
            } else {
                // Fallback to default text color if colors array is null or empty
                textView.setTextColor(ContextCompat.getColor(context, android.R.color.black));
            }

            return view;
        }
    }

    private void clearData() {
        // Clear the header text and the selected data
        spinnerCategory.setSelection(0);
        spinnerProduct.setSelection(0);
        spinnerQuantity.setSelection(0);
        textPoint.setText("Points:");
        textPrice.setText("Prices:");
        textPrice15.setText("Price@15:");
        textPrice25.setText("Price@25:");
        textPrice35.setText("Price@35:");
        textPrice42.setText("Price@42:");
        textPrice50.setText("Price@50:");
    }

    private void addNewData() {
        try {
        // Move the cleared data to the second set below
        // For example, you can move the data to the second set of TextViews below
        // You can also update the Product count TextView
        String point = textPoint.getText().toString().replace("Points: ", "");
        String price = textPrice.getText().toString().replace("Price: ", "");
        String price15 = textPrice15.getText().toString().replace("Price@15: ", "");
        String price25 = textPrice25.getText().toString().replace("Price@25: ", "");
        String price35 = textPrice35.getText().toString().replace("Price@35: ", "");
        String price42 = textPrice42.getText().toString().replace("Price@42: ", "");
        String price50 = textPrice50.getText().toString().replace("Price@50: ", "");
            // Add the selected data to the total points and prices
            totalPoint += Integer.parseInt(point);
            totalPrice += Integer.parseInt(price);
        } catch (Exception e) {
            Log.e(TAG, "Error adding data: " + e.getMessage());
        }
    }
    private void addNewRow() {
        try {
            String selectedPriceOption = spinnerPrices.getSelectedItem().toString();
            String selectedCategory = spinnerCategory.getSelectedItem().toString();
            String selectedProduct = spinnerProduct.getSelectedItem().toString();
            String selectedQuantity = spinnerQuantity.getSelectedItem().toString();

            // Parse the selected quantity
            int quantity = Integer.parseInt(selectedQuantity);

            String[] selectedProductData = null;
            for (String[] productData : categoryProductMap.get(selectedCategory)) {
                if (productData[1].equals(selectedProduct)) {
                    selectedProductData = productData;
                    break;
                }
            }

            if (selectedProductData != null) {
                LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                View rowView = inflater.inflate(R.layout.product_row, null);

                TextView textSerial = rowView.findViewById(R.id.text_sr_no);
                TextView textProduct = rowView.findViewById(R.id.text_product_name);
                TextView textRowQuantity = rowView.findViewById(R.id.text_quantity);  // Add this line
                TextView textRowPoint = rowView.findViewById(R.id.text_points);
                TextView textRowPrice = rowView.findViewById(R.id.text_prices);
                Button buttonDelete = rowView.findViewById(R.id.button_delete);

                textSerial.setText(String.valueOf(serialNumber));
                textProduct.setText(selectedProduct);
                textRowQuantity.setText(String.valueOf(quantity));  // Add this line

                double point = Double.parseDouble(selectedProductData[2]);
                double price;
                switch (selectedPriceOption) {
                    case "Price@Full":
                        price = Double.parseDouble(selectedProductData[3]);
                        break;
                    case "Price@15":
                        price = Double.parseDouble(selectedProductData[4]);
                        break;
                    case "Price@25":
                        price = Double.parseDouble(selectedProductData[5]);
                        break;
                    case "Price@35":
                        price = Double.parseDouble(selectedProductData[6]);
                        break;
                    case "Price@42":
                        price = Double.parseDouble(selectedProductData[7]);
                        break;
                    case "Price@50":
                        price = Double.parseDouble(selectedProductData[8]);
                        break;
                    default:
                        price = 0;
                }

                // Calculate total points and price for the row based on quantity
                double totalPointsForRow = point * quantity;
                double totalPriceForRow = price * quantity;

                textRowPrice.setText(String.format("%.0f", totalPriceForRow));
                textRowPoint.setText(String.format("%.2f", totalPointsForRow));

                container.addView(rowView);
                serialNumber++;

                totalPoint += totalPointsForRow;
                totalPrice += totalPriceForRow;
                totalProductsCount += quantity;
                // Check if totalPoint is less than 100 to add extra 118 to totalPrice
                if (totalPoint < 100 && !isExtraAdded) {
                    totalPrice += 118;
                    isExtraAdded = true;
                } else if (totalPoint > 100 && isExtraAdded) {
                    totalPrice -= 118; // Remove the extra 118 if totalPoint is now >= 100
                    isExtraAdded = false;
                }

                textTotalPoint.setText("Total Point: " + String.format("%.2f", totalPoint));
                textTotalPrice.setText("Total Price: " + totalPrice);
                textTotalProducts.setText("Total Products: " + totalProductsCount);

                buttonDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        container.removeView(rowView);
                        // Update total points and price when a row is removed
                        serialNumber--;
                        totalPoint -= totalPointsForRow;
                        totalPrice -= totalPriceForRow;
                        totalProductsCount -= quantity;  // Decrement total product count correctly
                        // Check if totalPoint is less than 100 to add or remove extra 118 from totalPrice
                        if (totalPoint < 100 && !isExtraAdded) {
                            totalPrice += 118;
                            isExtraAdded = true;
                        } else if (totalPoint > 100 && isExtraAdded) {
                            totalPrice -= 118;
                            isExtraAdded = false;
                        }

                        textTotalPoint.setText("Total Point:" + String.format("%.2f", totalPoint));
                        textTotalPrice.setText("Total Price: " + totalPrice);
                        textTotalProducts.setText("Total Products: " + totalProductsCount);
                        // Refresh serial numbers of remaining rows
                        refreshSerialNumbers();
                    }
                });

            } else {
                Log.e(TAG, "Selected product data is null");
            }
        } catch (NumberFormatException e) {
            Log.e(TAG, "Number format exception: " + e.getMessage());
        } catch (Exception e) {
            Log.e(TAG, "Exception in addNewRow: " + e.getMessage());
        }
    }
    private void refreshSerialNumbers() {
        int childCount = container.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View rowView = container.getChildAt(i);
            TextView textSerial = rowView.findViewById(R.id.text_sr_no);
            textSerial.setText(String.valueOf(i + 1));
        }
        serialNumber = childCount + 1;
    }
    private void clearAllRows() {
        // Remove all views from the container (LinearLayout)
        container.removeAllViews();

        // Reset serial number
        serialNumber = 1;
        totalProductsCount=0;
        // Reset total points and prices
        totalPoint = 0.0;
        totalPrice = 0;

        // Reset the flag
        isExtraAdded = false;

        // Update the TextViews to reflect the reset values
        textTotalPoint.setText("Total Point: " + String.format("%.2f", totalPoint));
        textTotalPrice.setText("Total Price: " + totalPrice);
    }
}
