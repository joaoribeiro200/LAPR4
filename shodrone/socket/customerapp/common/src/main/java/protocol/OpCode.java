package protocol;

import lombok.Getter;

@Getter
public enum OpCode {
    LOGIN(1),
    LOGOUT(2),    // proposal
    GET_SHOW_INFO(10),
    ANALYZE_PROPOSAL(11),
    CHECK_SHOWS_DATES(12),
    ACCEPT_REJECT_PROPOSAL(13),
    GET_PROPOSALS_INFO(14),

    // Response codes
    SUCCESS(100),
    ERROR(101),
    UNAUTHORIZED(102),
    INVALID_OPERATION(103);

    private final byte code;

    OpCode(int code) {
        this.code = (byte) code;
    }

    public static OpCode fromByte(byte code) {
        for (OpCode op : values()) {
            if (op.code == code) {
                return op;
            }
        }
        throw new IllegalArgumentException("Unknown OpCode: " + code);
    }
}

