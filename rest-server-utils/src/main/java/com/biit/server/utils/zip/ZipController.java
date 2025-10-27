package com.biit.server.utils.zip;

/*-
 * #%L
 * Rest Server Utils
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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
