package com.rytways.mssql.model;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.Column;

public class MyCompositeKey implements Serializable {

	@Column(name = "indent_no", length = 50, columnDefinition = "NVARCHAR(50)",nullable = false)
    private String indentNo;
	
	@Column(name="Line_no",nullable = false)
    private short LineNo;

    public MyCompositeKey() {}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MyCompositeKey)) return false;
        MyCompositeKey that = (MyCompositeKey) o;
        return Objects.equals(indentNo, that.indentNo) &&
               Objects.equals(LineNo, that.LineNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(indentNo, LineNo);
    }
}
