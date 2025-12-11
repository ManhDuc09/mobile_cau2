package com.example.myapplication.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Xml;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.DAO.CustomerDAO;
import com.example.myapplication.R;
import com.example.myapplication.model.Customer;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlSerializer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private static final int PICK_XML_FILE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        String username = getIntent().getStringExtra("username");
        if (username != null) {
            TextView tv = findViewById(R.id.txtWelcome);
            tv.setText("Welcome " + username);
        }
        // 🔹 Get UI references
        Button btnManager = findViewById(R.id.btnManager);
        Button btnExport = findViewById(R.id.btnExport);
        Button btnImport = findViewById(R.id.btnImport);
        Button btnChangePassword = findViewById(R.id.btnChangePassword);
        Button btnLogout = findViewById(R.id.btnLogout);

        // 🔹 Go to coupon (fragments activity)
        btnManager.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, PointsActivity.class);
            startActivity(i);
        });

        // 🔹 Export XML (placeholder)
        btnExport.setOnClickListener(v -> {
            exportXML();
        });

        // 🔹 Import XML (placeholder)
        btnImport.setOnClickListener(v -> {
            pickXMLFile();  // <-- OPEN FILE PICKER
        });

        // 🔹 Change password
        btnChangePassword.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, ChangePasswordActivity.class);

            i.putExtra("username", username);

            startActivity(i);
        });


        // 🔹 Logout
        btnLogout.setOnClickListener(v -> {
            finish(); // closes HomeActivity
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_XML_FILE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            importXML(uri);
        }
    }
    private void importXML(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(is, null);

            CustomerDAO dao = new CustomerDAO(this);
            Customer c = null;

            int event = parser.getEventType();

            while (event != XmlPullParser.END_DOCUMENT) {
                String tag = parser.getName();

                switch (event) {
                    case XmlPullParser.START_TAG:
                        if ("customer".equals(tag)) {
                            c = new Customer();
                        } else if (c != null) {

                            if ("phone".equals(tag))
                                c.setPhone(parser.nextText());

                            if ("point".equals(tag))
                                c.setPoint(Integer.parseInt(parser.nextText()));

                            if ("created_at".equals(tag))
                                c.setCreatedAt(parser.nextText());

                            if ("updated_at".equals(tag))
                                c.setUpdatedAt(parser.nextText());

                            if ("note".equals(tag))
                                c.setNote(parser.nextText());
                        }
                        break;

                    case XmlPullParser.END_TAG:
                        if ("customer".equals(tag)) {
                            dao.insertOrUpdate(c);
                        }
                        break;
                }

                event = parser.next();
            }

            Toast.makeText(this, "Import completed!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Import failed!", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }



    private void pickXMLFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("text/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_XML_FILE);
    }

    private void exportXML() {
        try {
            CustomerDAO dao = new CustomerDAO(this);
            List<Customer> list = dao.getAll();

            File dir = new File(getExternalFilesDir(null), "backup");
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, "customers.xml");
            FileOutputStream fos = new FileOutputStream(file);

            XmlSerializer xml = Xml.newSerializer();
            xml.setOutput(fos, "UTF-8");
            xml.startDocument("UTF-8", true);

            xml.startTag(null, "customers");

            for (Customer c : list) {
                xml.startTag(null, "customer");

                xml.startTag(null, "phone");
                xml.text(c.getPhone());
                xml.endTag(null, "phone");

                xml.startTag(null, "point");
                xml.text(String.valueOf(c.getPoint()));
                xml.endTag(null, "point");

                xml.startTag(null, "created_at");
                xml.text(c.getCreatedAt());
                xml.endTag(null, "created_at");

                xml.startTag(null, "updated_at");
                xml.text(c.getUpdatedAt());
                xml.endTag(null, "updated_at");

                xml.startTag(null, "note");
                xml.text(c.getNote() == null ? "" : c.getNote());
                xml.endTag(null, "note");

                xml.endTag(null, "customer");
            }

            xml.endTag(null, "customers");
            xml.endDocument();

            fos.close();

            Toast.makeText(this, "Export completed!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Export failed!", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }


}
