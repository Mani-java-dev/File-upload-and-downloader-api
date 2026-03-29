package com.file.uploaders.serviceimpl;

import com.file.uploaders.entity.OnlineUsers;
import com.file.uploaders.repository.FileUploadRepo;
import com.file.uploaders.service.UploaderService;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import javax.swing.*;
import java.io.*;
import java.util.*;
import java.util.List;

import static java.lang.System.out;

@Slf4j
@Service
public class UploadersServiceImpl implements UploaderService {

    private final FileUploadRepo fileUploadRepo;
    private UploadersServiceImpl(final FileUploadRepo fileUploadRepo){
        this.fileUploadRepo=fileUploadRepo;
    }

    @Override
    public String uploaderData(InputStream byteArrayInputStream) throws IOException {
        try(Workbook workbook= WorkbookFactory.create(byteArrayInputStream)){
            Sheet sheet=workbook.getSheetAt(0);
            Set<OnlineUsers> onlineUsersList=new HashSet<>();
            for(Row row:sheet){
                if(row.getRowNum()==0){
                    continue;
                }
                OnlineUsers onlineUsers=new OnlineUsers();
                onlineUsers.setUserName(row.getCell(0).getStringCellValue());
                onlineUsers.setUserMobileNumber(String.valueOf(row.getCell(1).getStringCellValue()));
                onlineUsers.setDateOfBirth(String.valueOf(row.getCell(2).getStringCellValue()));
                onlineUsers.setUserIdentityNumber(UUID.randomUUID().toString());
                log.info(onlineUsers.toString());
                onlineUsersList.add(onlineUsers);
            }
            fileUploadRepo.saveAll(onlineUsersList);
        }catch(Exception e){
            throw new RuntimeException(e.getMessage());
        }
        return "FileUploaded successfully";
    }

    @Override
    public ByteArrayInputStream  getAllUserRecord(String type) throws IOException {
        List<OnlineUsers> onlineUsers=fileUploadRepo.findAll();
        return type.equals("pdf")?pdfGenerater(onlineUsers):xlGenerator(onlineUsers);
    }

    public ByteArrayInputStream pdfGenerater(List<OnlineUsers> onlineUsers){
        Document document=new Document();
        ByteArrayOutputStream pdf=new ByteArrayOutputStream();
        try{
            PdfWriter.getInstance(document,pdf);
            document.open();
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("User Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.addCell("Name");
            table.addCell("DOB");
            table.addCell("number");
            for (OnlineUsers user : onlineUsers) {
                table.addCell(user.getUserName());
                table.addCell(user.getDateOfBirth());
                table.addCell(user.getUserMobileNumber());
            }
            document.add(table);
            document.close();

            return new ByteArrayInputStream(pdf.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ByteArrayInputStream xlGenerator(List<OnlineUsers> onlineUsers){
        try(Workbook workbook=new XSSFWorkbook();
            ByteArrayOutputStream out=new ByteArrayOutputStream()){

            Sheet sheet=workbook.createSheet("users");

            Row Header=sheet.createRow(0);
            Header.createCell(0).setCellValue("Name");
            Header.createCell(1).setCellValue("DOB");
            Header.createCell(2).setCellValue("number");
            Header.createCell(3).setCellValue("uniquesId");
            int iteration=0;
            for(OnlineUsers user:onlineUsers) {
                iteration++;
                Row row = sheet.createRow(iteration);
                row.createCell(0).setCellValue(user.getUserName());
                row.createCell(1).setCellValue(user.getDateOfBirth());
                row.createCell(2).setCellValue(user.getUserMobileNumber());
                row.createCell(3).setCellValue(user.getUserIdentityNumber());
            }
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
