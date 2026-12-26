/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Modifications Copyright 2026 - present the TODAY authors.

package infra.ldap.filter;

import org.jspecify.annotations.Nullable;

import infra.ldap.support.LdapEncoder;

/**
 * Abstract superclass for filters that compare values.
 *
 * @author Mattias Hellborg Arthursson
 */
public abstract class CompareFilter extends AbstractFilter {

  private final String attribute;

  private final String encodedValue;

  private final String operator;

  /**
   * Override to perform special encoding in subclass.
   *
   * @param value the value to encode.
   * @return properly escaped value.
   */
  protected String encodeValue(String value) {
    return LdapEncoder.filterEncode(value);
  }

  /**
   * Construct a filter, encoding the value automatically.
   *
   * @param attribute the attribute name
   * @param operator the comparison operator; for example, {@code =}, {@code ~=}
   * @param value the value to encode
   * @throws IllegalArgumentException if the attribute is not a valid RFC 4512 attribute description
   */
  protected CompareFilter(String attribute, String operator, String value) {
    this.attribute = AttributeDescriptions.validate(attribute);
    this.encodedValue = encodeValue(value);
    this.operator = operator;
  }

  /**
   * Construct a filter, specifying the comparison {@code operator} as well as the
   * already-encoded value.
   *
   * @param attribute the attribute name
   * @param operator the comparison operator; for example, {@code =}, {@code ~=}
   * @param value the original string, or {@code null} for a binary value
   * @param encodedValue the already-encoded value
   * @throws IllegalArgumentException if the attribute is not a valid RFC 4512 attribute description
   */
  protected CompareFilter(String attribute, String operator, @Nullable String value, String encodedValue) {
    this.attribute = AttributeDescriptions.validate(attribute);
    this.encodedValue = encodedValue;
    this.operator = operator;
  }

  /*
   * @see infra.ldap.filter.AbstractFilter#encode(java.lang.StringBuilder)
   */
  @Override
  public StringBuilder encode(StringBuilder buff) {
    buff.append('(');
    buff.append(this.attribute).append(this.operator).append(this.encodedValue);
    buff.append(')');
    return buff;
  }

  /**
   * For testing purposes.
   *
   * @return the encoded value.
   */
  String getEncodedValue() {
    return this.encodedValue;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof CompareFilter that)) {
      return false;
    }
    if (getClass() != o.getClass()) {
      return false;
    }

    if (!this.attribute.equals(that.attribute)) {
      return false;
    }
    return this.encodedValue.equals(that.encodedValue);
  }

  @Override
  public int hashCode() {
    int result = this.attribute.hashCode();
    result = 31 * result + this.encodedValue.hashCode();
    return result;
  }

}
