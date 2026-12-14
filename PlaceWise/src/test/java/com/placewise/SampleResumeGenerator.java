package com.placewise;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SampleResumeGenerator {

    @Test
    void generateSampleResumes() throws Exception {
        File dir = new File("resumes");
        if (!dir.exists()) dir.mkdirs();

        // 1. High Score PDF Resume (Aman Sharma - Google/Microsoft Match)
        File highPdf = new File(dir, "Aman_Sharma_High_Score_Resume.pdf");
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                cs.setLeading(16f);
                cs.newLineAtOffset(50, 720);

                cs.showText("Aman Sharma - Senior Student Resume");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("Email: aman.sharma@chitkara.edu.in | Phone: +91 9876543210 | GitHub: github.com/amansharma");
                cs.newLine(); cs.newLine();

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("EDUCATION");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("Bachelor of Technology in Computer Science and Engineering (CSE)");
                cs.newLine();
                cs.showText("Chitkara University, Punjab | CGPA: 8.85 / 10.0 | Expected Graduation: 2025");
                cs.newLine(); cs.newLine();

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("TECHNICAL SKILLS");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("Languages: Java 17, Python, SQL, TypeScript");
                cs.newLine();
                cs.showText("Frameworks: Spring Boot, Hibernate, REST API, React, Microservices");
                cs.newLine();
                cs.showText("Databases & Cloud: MySQL, Redis, AWS, Docker, Kubernetes, Linux, Git, CI/CD");
                cs.newLine();
                cs.showText("Core: Data Structures, Algorithms, System Design, Concurrency, JUnit");
                cs.newLine(); cs.newLine();

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("PROJECTS");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("1. Smart Placement Portal (Spring Boot, MySQL, REST API, Docker)");
                cs.newLine();
                cs.showText("   Engineered full-stack Java platform serving 1000+ students with 99.9% uptime.");
                cs.newLine();
                cs.showText("   Reduced query latency by 45% using indexed MySQL schemas and connection pooling.");
                cs.newLine();
                cs.showText("2. Distributed Trading Engine (Java, Algorithms, System Design, Concurrency)");
                cs.newLine();
                cs.showText("   Architected order matching engine processing 10,000 transactions per second.");
                cs.newLine(); cs.newLine();

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("CERTIFICATIONS");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("• Oracle Certified Associate: Java SE 8 Programmer");
                cs.newLine();
                cs.showText("• AWS Certified Cloud Practitioner");
                cs.endText();
            }
            doc.save(highPdf);
        }
        assertTrue(highPdf.exists());

        // 2. Moderate Score DOCX Resume (Rahul Gupta)
        File modDocx = new File(dir, "Rahul_Gupta_Moderate_Resume.docx");
        try (XWPFDocument docx = new XWPFDocument();
             FileOutputStream fos = new FileOutputStream(modDocx)) {
            XWPFParagraph p1 = docx.createParagraph();
            XWPFRun r1 = p1.createRun();
            r1.setBold(true);
            r1.setFontSize(14);
            r1.setText("Rahul Gupta - Student Profile");

            XWPFParagraph p2 = docx.createParagraph();
            XWPFRun r2 = p2.createRun();
            r2.setText("Email: rahul.gupta@chitkara.edu.in | Phone: +91 9876543212");

            XWPFParagraph p3 = docx.createParagraph();
            XWPFRun r3 = p3.createRun();
            r3.setBold(true);
            r3.setText("EDUCATION");

            XWPFParagraph p4 = docx.createParagraph();
            XWPFRun r4 = p4.createRun();
            r4.setText("B.Tech in Information Technology (IT), Chitkara University, CGPA: 7.45, 2025");

            XWPFParagraph p5 = docx.createParagraph();
            XWPFRun r5 = p5.createRun();
            r5.setBold(true);
            r5.setText("TECHNICAL SKILLS");

            XWPFParagraph p6 = docx.createParagraph();
            XWPFRun r6 = p6.createRun();
            r6.setText("Java, SQL, MySQL, HTML, CSS, JavaScript, Git, REST API");

            XWPFParagraph p7 = docx.createParagraph();
            XWPFRun r7 = p7.createRun();
            r7.setBold(true);
            r7.setText("PROJECTS");

            XWPFParagraph p8 = docx.createParagraph();
            XWPFRun r8 = p8.createRun();
            r8.setText("Library Management System: Built in Core Java and JDBC. Simple desktop application.");

            XWPFParagraph p9 = docx.createParagraph();
            XWPFRun r9 = p9.createRun();
            r9.setBold(true);
            r9.setText("CERTIFICATIONS");

            XWPFParagraph p10 = docx.createParagraph();
            XWPFRun r10 = p10.createRun();
            r10.setText("Coursera Full Stack Web Development Specialization");

            docx.write(fos);
        }
        assertTrue(modDocx.exists());

        // 3. Low Score PDF Resume (Rohan Mehra - Mechanical / Ineligible for SDE)
        File lowPdf = new File(dir, "Rohan_Mehra_Low_Score_Resume.pdf");
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                cs.setLeading(16f);
                cs.newLineAtOffset(50, 720);

                cs.showText("Rohan Mehra - Mechanical Engineering Resume");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("Email: rohan.mehra@chitkara.edu.in | Phone: +91 9876543213");
                cs.newLine(); cs.newLine();

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("EDUCATION");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("B.Tech Mechanical Engineering (ME), Chitkara University, CGPA: 6.20, 2 Backlogs");
                cs.newLine(); cs.newLine();

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("SKILLS");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("AutoCAD, SolidWorks, Thermodynamics, Basic Python");
                cs.newLine(); cs.newLine();

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.showText("PROJECTS");
                cs.newLine();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.showText("Automated robotic arm arm mechanical design simulation.");
                cs.endText();
            }
            doc.save(lowPdf);
        }
        assertTrue(lowPdf.exists());
    }
}
