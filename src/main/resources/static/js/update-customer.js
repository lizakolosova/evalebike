import { handlePatchForm } from './patch-user.js';

handlePatchForm({
    endpointPrefix: 'customers',
    idAttr: 'data-customer-id',
    onSuccess: () => window.location.reload()
});