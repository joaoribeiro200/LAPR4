package protocol;

import lombok.Getter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.logging.Logger;
import java.util.logging.Level;

@Getter
public class ProtocolMessage {
    private static final Logger LOGGER = Logger.getLogger(ProtocolMessage.class.getName());
    private static final int MAX_DATA_LENGTH = 1024 * 1024; // 1MB max data length
    
    private OpCode opCode;
    private byte[] data;

    public ProtocolMessage(OpCode opCode, byte[] data) {
        if (opCode == null) {
            throw new IllegalArgumentException("OpCode cannot be null");
        }
        this.opCode = opCode;
        this.data = data != null ? data : new byte[0];
        
        if (this.data.length > MAX_DATA_LENGTH) {
            throw new IllegalArgumentException("Data length exceeds maximum allowed size of " + MAX_DATA_LENGTH + " bytes");
        }
    }

    public ProtocolMessage(OpCode opCode, String message) {
        this(opCode, message != null ? message.getBytes() : new byte[0]);
    }

    public String getDataAsString() { 
        return new String(data); 
    }

    // Serialize: [OpCode(1byte)][DataLength(4bytes)][Data(variable)]
    public void writeTo(DataOutputStream out) throws IOException {
        if (out == null) {
            throw new IllegalArgumentException("DataOutputStream cannot be null");
        }

        try {
            out.writeByte(opCode.getCode());
            out.writeInt(data.length);
            if (data.length > 0) {
                out.write(data);
            }
            out.flush();
            LOGGER.fine("Message written successfully: OpCode=" + opCode + ", DataLength=" + data.length);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to write message: " + e.getMessage(), e);
            throw new IOException("Failed to write message: " + e.getMessage(), e);
        }
    }

    // Deserialize
    public static ProtocolMessage readFrom(DataInputStream in) throws IOException {
        if (in == null) {
            throw new IllegalArgumentException("DataInputStream cannot be null");
        }

        try {
            // Read opcode
            byte opCodeByte = in.readByte();
            OpCode opCode;
            try {
                opCode = OpCode.fromByte(opCodeByte);
            } catch (IllegalArgumentException e) {
                LOGGER.warning("Received unknown opcode: " + opCodeByte);
                throw new IOException("Invalid protocol: Unknown opcode " + opCodeByte, e);
            }

            // Read data length
            int dataLength = in.readInt();
            if (dataLength < 0) {
                throw new IOException("Invalid protocol: Negative data length received: " + dataLength);
            }
            if (dataLength > MAX_DATA_LENGTH) {
                throw new IOException("Invalid protocol: Data length exceeds maximum allowed size: " + dataLength);
            }

            // Read data
            byte[] data = new byte[dataLength];
            if (dataLength > 0) {
                int bytesRead = in.read(data);
                if (bytesRead != dataLength) {
                    throw new IOException("Invalid protocol: Expected " + dataLength + " bytes but read " + bytesRead);
                }
            }

            LOGGER.fine("Message read successfully: OpCode=" + opCode + ", DataLength=" + dataLength);
            return new ProtocolMessage(opCode, data);

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to read message: " + e.getMessage(), e);
            throw new IOException("Failed to read message: " + e.getMessage(), e);
        }
    }
}
