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

package infra.ldap.itest.core;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.controls.VirtualListViewRequestControl;
import com.unboundid.ldap.sdk.controls.VirtualListViewResponseControl;
import com.unboundid.ldap.sdk.migrate.jndi.JNDIConverter;

import java.io.IOException;
import java.util.List;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.SearchControls;
import javax.naming.ldap.Control;
import javax.naming.ldap.LdapContext;
import javax.naming.ldap.SortControl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import infra.beans.factory.annotation.Autowired;
import infra.ldap.core.DirContextProcessor;
import infra.ldap.core.LdapTemplate;
import infra.ldap.itest.Person;
import infra.ldap.itest.PersonContextMapper;
import infra.test.context.ContextConfiguration;
import infra.test.context.junit.jupiter.InfraExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the virtual list view search result capability of LdapTemplate.
 * The test should reflect the example in Chapter 7 of the
 * <a href= "https://www3.tools.ietf.org/html/draft-ietf-ldapext-ldapv3-vlv-09">Virtual
 * List View RFC draft</a>.
 *
 * <blockquote> Here we walk through the client-server interaction for a specific virtual
 * list view example: The task is to display a list of all 78564 persons in the US company
 * "Ace Industry". This will be done by creating a graphical user interface object to
 * display the list contents, and by repeatedly sending different versions of the same
 * virtual list view search request to the server. The list view displays 20 entries on
 * the screen at a time.
 * <p>
 * We form a search with baseObject of "o=Ace Industry,c=us"; scope of wholeSubtree; and
 * filter of "(objectClass=person)". We attach a server-side sort control [SSS] to the
 * search request, specifying ascending sort on attribute "cn". To this search request, we
 * attach a virtual list view request control with contents determined by the user
 * activity and send the search request to the server. We display the results from each
 * search result entry in the list window and update the slider position.
 * <p>
 * When the list view is first displayed, we want to initialize the contents showing the
 * beginning of the list. Therefore, we set beforeCount to 0, afterCount to 19,
 * contentCount to 0, offset to 1 and send the request to the server. The server duly
 * returns the first 20 entries in the list, plus a content count of 78564 and
 * targetPosition of 1. We therefore leave the scroll bar slider at its current location
 * (the top of its range).
 * <p>
 * Say that next the user drags the scroll bar slider down to the bottom of its range. We
 * now wish to display the last 20 entries in the list, so we set beforeCount to 19,
 * afterCount to 0, contentCount to 78564, offset to 78564 and send the request to the
 * server. The server returns the last 20 entries in the list, plus a content count of
 * 78564 and a targetPosition of 78564.
 * <p>
 * Next the user presses a page up key. Our page size is 20, so we set beforeCount to 0,
 * afterCount to 19, contentCount to 78564, offset to 78564-19-20 and send the request to
 * the server. The server returns the preceding 20 entries in the list, plus a content
 * count of 78564 and a targetPosition of 78525.
 * <p>
 * Now the user grabs the scroll bar slider and drags it to 68% of the way down its
 * travel. 68% of 78564 is 53424 so we set beforeCount to 9, afterCount to 10,
 * contentCount to 78564, offset to 53424 and send the request to the server. The server
 * returns the preceding 20 entries in the list, plus a content count of 78564 and a
 * targetPosition of 53424.
 * <p>
 * Lastly, the user types the letter "B". We set beforeCount to 9, afterCount to 10 and
 * greaterThanOrEqual to "B". The server finds the first entry in the list not less than
 * "B", let's say "Babs Jensen", and returns the nine preceding entries, the target entry,
 * and the proceeding 10 entries. The server returns a content count of 78564 and a
 * targetPosition of 5234 and so the client updates its scroll bar slider to 6.7% of full
 * scale. </blockquote>
 *
 * @author Ulrik Sandberg
 */
@ExtendWith(InfraExtension.class)
@ContextConfiguration(locations = { "/conf/ldapTemplateTestContext.xml" })
public class LdapTemplateVirtualListViewSearchITests {

	@Autowired
	private LdapTemplate tested;

	private static final String BASE_STRING = "";

	private static final String FILTER_STRING = "(objectClass=person)";

	@Test
	void testSearchUsingVirtualListView() {
		var first = search(new VirtualListViewRequestControl(1, 0, 19, 0, null), 1, "Adam Ace");
		var last = search(new VirtualListViewRequestControl(78564, 19, 0, first.getContentCount(), first.getContextID()),
				78564, "Xavier Zyxel");
		var previous = search(new VirtualListViewRequestControl(78525, 0, 19, last.getContentCount(), last.getContextID()),
				78525, "William Schnyder");
		var middle = search(new VirtualListViewRequestControl(53424, 9, 10, previous.getContentCount(), previous.getContextID()),
				53424, "Peter Sellers");
		search(new VirtualListViewRequestControl("B", 9, 10, middle.getContextID()), 5234, "Babs Jensen");
	}

	private VirtualListViewResponseControl search(VirtualListViewRequestControl request, int position, String name) {
		SearchControls controls = new SearchControls();
		controls.setSearchScope(SearchControls.SUBTREE_SCOPE);
		var processor = new VirtualListViewProcessor(request);
		List<Person> people = this.tested.search(BASE_STRING, FILTER_STRING, controls, new PersonContextMapper(), processor);
		assertThat(processor.response).isNotNull();
		assertThat(processor.response.getResultCode()).isEqualTo(ResultCode.SUCCESS);
		assertThat(processor.response.getContentCount()).isEqualTo(78564);
		assertThat(processor.response.getTargetPosition()).isEqualTo(position);
		assertThat(people).hasSize(20);
		assertThat(people.get(request.getBeforeCount()).getFullname()).isEqualTo(name);
		return processor.response;
	}

	private static final class VirtualListViewProcessor implements DirContextProcessor {

		private final VirtualListViewRequestControl request;

		private VirtualListViewResponseControl response;

		VirtualListViewProcessor(VirtualListViewRequestControl request) {
			this.request = request;
		}

		@Override
		public void preProcess(DirContext context) throws NamingException {
			try {
				((LdapContext) context).setRequestControls(new Control[] {
						new SortControl("cn", true), JNDIConverter.convertControl(this.request) });
			}
			catch (IOException ex) {
				throw new IllegalStateException("Cannot encode the sort control", ex);
			}
		}

		@Override
		public void postProcess(DirContext context) throws NamingException {
			Control[] controls = ((LdapContext) context).getResponseControls();
			if (controls == null) {
				return;
			}
			for (Control control : controls) {
				if (VirtualListViewResponseControl.VIRTUAL_LIST_VIEW_RESPONSE_OID.equals(control.getID())) {
					try {
						this.response = new VirtualListViewResponseControl(control.getID(), control.isCritical(),
								JNDIConverter.convertControl(control).getValue());
					}
					catch (LDAPException ex) {
						throw new IllegalStateException("Cannot decode the virtual list view response", ex);
					}
				}
			}
		}

	}

}
