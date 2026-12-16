/*
 * Copyright 2014-2015 Groupon, Inc
 * Copyright 2014-2015 The Billing Project, LLC
 *
 * The Billing Project licenses this file to you under the Apache License, version 2.0
 * (the "License"); you may not use this file except in compliance with the
 * License.  You may obtain a copy of the License at:
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.killbill.billing.invoice.plugin.api;

import java.util.List;

import org.killbill.billing.invoice.api.Invoice;
import org.killbill.billing.invoice.api.InvoiceItem;
import org.killbill.billing.payment.api.PluginProperty;
import org.killbill.billing.util.callcontext.CallContext;

public interface InvoicePluginApi {

    PriorInvoiceResult priorCall(InvoiceContext context, Iterable<PluginProperty> properties);

    /**
     * Returns additional invoice items (setup fees, VAT tax, etc) to be added to the invoice upon creation
     *
     * @param invoice the invoice that is being created
     * @param dryRun  if true, the invoice won't be persisted
     * @param context the call context
     * @return the list of additional invoice items to add to the new invoice
     */
    AdditionalItemsResult getAdditionalInvoiceItems(Invoice invoice, boolean dryRun, Iterable<PluginProperty> properties, InvoiceContext context);

    /**
     * Returns additional invoice items (credits, etc.) to be added to a DRAFT invoice while it is being committed
     * <p>
     * This is invoked when a DRAFT invoice is explicitly committed through the invoice user api. It is not invoked when
     * Kill Bill generates an invoice, even if a DRAFT invoice is being reused and committed as part of that process
     * (see {@link #getAdditionalInvoiceItems(Invoice, boolean, Iterable, InvoiceContext)} in that case), nor when a
     * parent invoice is automatically committed.
     * <p>
     * The additional items are persisted atomically with the transition to COMMITTED. The same restrictions as for
     * {@link #getAdditionalInvoiceItems(Invoice, boolean, Iterable, InvoiceContext)} apply regarding the type of items
     * which can be returned.
     * <p>
     * By default, no additional items are added.
     *
     * @param invoice    the invoice that is being committed, in its current state (i.e. its status is still DRAFT)
     * @param properties plugin properties
     * @param context    the invoice context
     * @return the additional invoice items to add to the invoice, or null if there are none
     */
    default AdditionalItemsResult getAdditionalInvoiceItemsOnCommit(final Invoice invoice, final Iterable<PluginProperty> properties, final InvoiceContext context) {
        return null;
    }

    InvoiceGroupingResult getInvoiceGrouping(Invoice invoice, boolean dryRun, Iterable<PluginProperty> properties, InvoiceContext context);

    OnSuccessInvoiceResult onSuccessCall(InvoiceContext context, Iterable<PluginProperty> properties);

    OnFailureInvoiceResult onFailureCall(InvoiceContext context, Iterable<PluginProperty> properties);
}
