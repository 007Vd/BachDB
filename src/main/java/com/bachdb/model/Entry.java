package com.bachdb.model;

public class Entry {
    public enum Operation{
        SET, DELETE 
    }
    // no GET because startup of DB will call upon a log of instructions to build it again
    private final Operation operation;
    private final String key;
    private final String value;

    public Entry(Operation operation, String key, String value){
        if(operation==null){
            throw new IllegalArgumentException("Operation cannot be null");
        }

        if(key==null || key.isEmpty()){
            throw new IllegalArgumentException("Key cannot be null or empty" );
        }

        if (operation == Operation.SET && value == null) {
            throw new IllegalArgumentException("SET operation requires a value");
        }

        this.operation= operation;
        this.key= key;
        this.value= value;
    }

    public Operation getOperation(){
        return operation;
    }

    public String getKey(){
        return key;
    }

    public String getValue(){
        return value;
    }


}
