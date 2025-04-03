package com.biit.server.utils.zip;

import com.biit.server.utils.exceptions.InvalidZipException;
import org.springframework.stereotype.Controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Controller
public class ZipController {

    public byte[] createZipData(List<ZipContent> content) throws IOException {
        if (content == null || content.isEmpty()) {
            return new byte[0];
        }
        final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        final ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
        for (ZipContent zipContent : content) {
            try {
                final ZipEntry entry = new ZipEntry(zipContent.getName() + "." + zipContent.getExtension());
                zipOutputStream.putNextEntry(entry);
                final byte[] data = zipContent.getContent();
                zipOutputStream.write(data, 0, data.length);
                zipOutputStream.closeEntry();
            } catch (IOException e) {
                throw new InvalidZipException(this.getClass(), e);
            }
        }
        zipOutputStream.close();
        return byteArrayOutputStream.toByteArray();
    }
}
