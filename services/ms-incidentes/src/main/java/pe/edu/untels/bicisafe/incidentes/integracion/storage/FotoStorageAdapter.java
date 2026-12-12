package pe.edu.untels.bicisafe.incidentes.integracion.storage;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import pe.edu.untels.bicisafe.compartido.excepcion.IntegracionExcepcion;
import pe.edu.untels.bicisafe.incidentes.service.ProveedorFotos;

/**
 * Supabase Storage adapter for optional incident photos (HU-11).
 *
 * <p>Accepts only JPG/PNG up to 2 MB, compresses images larger than 1 MB and stores
 * nothing in the relational database except the public URL returned by Supabase.
 */
@Component
public class FotoStorageAdapter implements ProveedorFotos {

    static final int LIMITE_ENTRADA_BYTES = 2 * 1024 * 1024;
    static final int OBJETIVO_BYTES = 1024 * 1024;

    private static final double[] FACTORES_ESCALA = {1.0, 0.8, 0.6, 0.4};
    private static final double[] CALIDADES_JPEG = {0.85, 0.7, 0.55, 0.4};

    private final RestClient clienteHttp;
    private final String urlBase;
    private final String bucket;
    private final String claveApi;

    public FotoStorageAdapter(
            RestClient.Builder constructorCliente,
            @Value("${app.storage.supabase.url:}") String urlBase,
            @Value("${app.storage.supabase.bucket:bicisafe-fotos}") String bucket,
            @Value("${app.storage.supabase.api-key:}") String claveApi) {
        this.urlBase = urlBase.endsWith("/") ? urlBase.substring(0, urlBase.length() - 1) : urlBase;
        this.bucket = bucket;
        this.claveApi = claveApi;
        this.clienteHttp = constructorCliente.baseUrl(this.urlBase).build();
    }

    @Override
    public String subirFoto(byte[] contenido, String nombreArchivo, String contentType) {
        String tipo = normalizarTipo(contentType);
        validar(contenido, tipo);

        byte[] bytes = comprimir(contenido);
        String extension = "image/png".equals(tipo) && bytes.length == contenido.length ? ".png" : ".jpg";
        String objeto = UUID.randomUUID() + extension;

        try {
            clienteHttp.post()
                    .uri("/storage/v1/object/" + bucket + "/" + objeto)
                    .header("Authorization", "Bearer " + claveApi)
                    .header("apikey", claveApi)
                    .header("x-upsert", "true")
                    .contentType(mediaType(tipo))
                    .body(bytes)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException excepcion) {
            throw new IntegracionExcepcion("No se pudo guardar la foto. Intenta nuevamente.");
        }

        return urlBase + "/storage/v1/object/public/" + bucket + "/" + objeto;
    }

    private void validar(byte[] contenido, String tipo) {
        if (!"image/jpeg".equals(tipo) && !"image/png".equals(tipo)) {
            throw new IntegracionExcepcion("La foto debe ser un archivo JPG o PNG.");
        }
        if (contenido == null || contenido.length == 0) {
            throw new IntegracionExcepcion("El archivo de foto está vacío.");
        }
        if (contenido.length > LIMITE_ENTRADA_BYTES) {
            throw new IntegracionExcepcion("La foto no puede superar los 2 MB.");
        }
        if (urlBase.isBlank() || bucket.isBlank() || claveApi.isBlank()) {
            throw new IntegracionExcepcion("El almacenamiento de fotos no está configurado.");
        }
    }

    private MediaType mediaType(String tipo) {
        return "image/png".equals(tipo) ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
    }

    private String normalizarTipo(String contentType) {
        if (contentType == null) {
            return "";
        }
        String limpio = contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        return "image/jpg".equals(limpio) ? "image/jpeg" : limpio;
    }

    /** Re-encodes with progressively lower quality/scale until the image fits in 1 MB. */
    byte[] comprimir(byte[] contenido) {
        if (contenido.length <= OBJETIVO_BYTES) {
            return contenido;
        }
        BufferedImage original;
        try {
            original = ImageIO.read(new ByteArrayInputStream(contenido));
        } catch (Exception excepcion) {
            throw new IntegracionExcepcion("La imagen no es válida o está corrupta.");
        }
        if (original == null) {
            throw new IntegracionExcepcion("La imagen no es válida o está corrupta.");
        }

        for (double factor : FACTORES_ESCALA) {
            BufferedImage reducida = reducir(original, factor);
            for (double calidad : CALIDADES_JPEG) {
                byte[] candidato = codificarJpeg(reducida, calidad);
                if (candidato.length <= OBJETIVO_BYTES) {
                    return candidato;
                }
            }
        }
        throw new IntegracionExcepcion("No se pudo comprimir la foto por debajo de 1 MB.");
    }

    private BufferedImage reducir(BufferedImage original, double factor) {
        if (factor >= 1.0) {
            return original;
        }
        int ancho = Math.max(1, (int) (original.getWidth() * factor));
        int alto = Math.max(1, (int) (original.getHeight() * factor));
        Image escalada = original.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        BufferedImage resultado = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D graficos = resultado.createGraphics();
        graficos.setColor(Color.WHITE);
        graficos.fillRect(0, 0, ancho, alto);
        graficos.drawImage(escalada, 0, 0, null);
        graficos.dispose();
        return resultado;
    }

    private byte[] codificarJpeg(BufferedImage imagen, double calidad) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            ImageWriter escritor = ImageIO.getImageWritersByFormatName("jpg").next();
            try (ImageOutputStream flujo = ImageIO.createImageOutputStream(salida)) {
                escritor.setOutput(flujo);
                ImageWriteParam parametros = escritor.getDefaultWriteParam();
                parametros.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                parametros.setCompressionQuality((float) calidad);
                escritor.write(null, new javax.imageio.IIOImage(imagen, null, null), parametros);
            } finally {
                escritor.dispose();
            }
        } catch (Exception excepcion) {
            throw new IntegracionExcepcion("No se pudo procesar la imagen.");
        }
        return salida.toByteArray();
    }
}
